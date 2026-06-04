package ar.edu.unsam.phm.service

import ar.edu.unsam.phm.domain.HomeCache
import ar.edu.unsam.phm.domain.Libro
import ar.edu.unsam.phm.domain.Usuario
import ar.edu.unsam.phm.dto.FiltroLibroDTO
import ar.edu.unsam.phm.dto.LibroDTO
import ar.edu.unsam.phm.dto.LibroDetalleDTO
import ar.edu.unsam.phm.dto.LibroUsuarioDTO
import ar.edu.unsam.phm.dto.PageDTO
import ar.edu.unsam.phm.exception.BusinessException
import ar.edu.unsam.phm.exception.ElementDoesNotExistException
import ar.edu.unsam.phm.mapper.LibroMapper
import ar.edu.unsam.phm.mapper.PageMapper
import ar.edu.unsam.phm.repository.HomeCacheRepository
import ar.edu.unsam.phm.repository.LibroRepository
import ar.edu.unsam.phm.repository.ReservaRepository
import ar.edu.unsam.phm.security.SecurityUtils
import ar.edu.unsam.phm.service.helpers.BibliokarmaCalculator
import jakarta.transaction.Transactional
import org.bson.types.ObjectId
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.stereotype.Service
import java.time.LocalDate
import java.time.temporal.ChronoUnit

@Service
class LibroService {
    @Autowired
    private lateinit var analyticsService: AnalyticsService
    @Autowired
    private lateinit var libroRepository: LibroRepository
    @Autowired
    private lateinit var usuarioService: UsuarioService
    @Autowired
    private lateinit var reservaRepository: ReservaRepository
    @Autowired
    private lateinit var homeCacheRepository: HomeCacheRepository

    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////

    fun obtenerActivoPorId(id: ObjectId): Libro = libroRepository.findByIdAndActivoTrue(id)
            .orElseThrow { ElementDoesNotExistException("Libro $id no encontrado") }

    fun obtenerLibroParaEdicion(id: ObjectId, userId: Long): Libro {
        val libro = obtenerActivoPorId(id)

        if (libro.duenioId != userId) throw BusinessException("No tenés permisos para editar este libro")

        return libro
    }

    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////

    fun obtenerDetalle(id: ObjectId, desde: LocalDate?, hasta: LocalDate?): LibroDetalleDTO {
        val libro = obtenerActivoPorId(id)
        val lectorId = SecurityUtils.getCurrentUserId()
        val lector = usuarioService.getUsuarioPorId(lectorId)

        //Logea el click
        analyticsService.logDetalleLibroClick(lector,libro)

        //Luego actualiza el top 10 en redis
        val librosPage = libroRepository.searchPaged(
            "",
            listOf(),
            0,
            1500,
            "",
            "",
            LocalDate.now(),
            LocalDate.now().plusDays(1),
            false,
            0,
            10,
            "clickCount",
            -1
        )

        val librosDTO = librosPage.data.map { libro ->
            val bibliokarma = calcularBibliokarma(libro, lector, LocalDate.now(), LocalDate.now().plusDays(1))

            LibroMapper.toDTO(libro).copy(
                bibliokarma = bibliokarma
            )
        }

        val resultado = PageMapper.toDTO(
            librosDTO,
            0,
            10,
            librosPage.metadata.first().total
        )

        homeCacheRepository.save(HomeCache("home", resultado))

        // Resto de calculos
        val fechaDesde = desde ?: LocalDate.now()
        val fechaHasta = hasta ?: fechaDesde.plusDays(1)

        val bibliokarmaCalculado = BibliokarmaCalculator.calcular(
            libro,
            lector,
            libro.cantidadDeReservas,
            fechaDesde,
            fechaHasta
        )

        return LibroMapper.toDetalleDTO(libro).copy(bibliokarma = bibliokarmaCalculado)
    }

    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////

    fun buscarLibrosPaginados(filtros: FiltroLibroDTO, userId: Long): PageDTO<LibroDTO> {

        if (esHome(filtros)) {
            val cache = homeCacheRepository.findById("home")

            if (cache.isPresent) return cache.get().libros
        }


        val lector = usuarioService.getUsuarioPorId(userId)

        val tituloQuery = if (filtros.titulo.isNullOrBlank()) ".*" else filtros.titulo
        val isbnQuery = if (filtros.isbn.isNullOrBlank()) ".*" else filtros.isbn
        val duenioNombreFiltro = if (filtros.prestadoPorUsuario.isNullOrBlank()) ".*" else filtros.prestadoPorUsuario

        val sortField = when (filtros.sortBy.lowercase()) {
            "autor" -> "autor"
            "titulo" -> "titulo"
            "duenionombre" -> "duenioNombre"
            "clickcount" -> "clickCount"
            else -> "clickCount"
        }

        val direction = if (filtros.direction.equals("desc", ignoreCase = true)) {
            Sort.Direction.DESC
        } else {
            Sort.Direction.ASC
        }

        val sort = Sort.by(direction, sortField).and(Sort.by(Sort.Direction.ASC, "_id"))
        val pageRequest = PageRequest.of(filtros.page, filtros.size, sort)

        val librosPage = if (filtros.generos.isNullOrEmpty()) {
            libroRepository.searchPaged(
                tituloQuery,
                listOf(),
                filtros.paginasMin,
                filtros.paginasMax,
                isbnQuery,
                duenioNombreFiltro,
                filtros.desde,
                filtros.hasta,
                false,
                pageRequest.offset,
                pageRequest.pageSize,
                pageRequest.sort.first().property,
                if (pageRequest.sort.first().direction == Sort.Direction.ASC) 1 else -1
            )
        } else {
            libroRepository.searchPaged(
                tituloQuery,
                filtros.generos,
                filtros.paginasMin,
                filtros.paginasMax,
                isbnQuery,
                duenioNombreFiltro,
                filtros.desde,
                filtros.hasta,
                true,
                pageRequest.offset,
                pageRequest.pageSize,
                pageRequest.sort.first().property,
                if (pageRequest.sort.first().direction == Sort.Direction.ASC) 1 else -1
            )
        }

        val librosDTO = librosPage.data.map { libro ->
            val bibliokarma = calcularBibliokarma(libro, lector, filtros.desde, filtros.hasta)

            LibroMapper.toDTO(libro).copy(
                bibliokarma = bibliokarma
            )
        }

        val resultado = PageMapper.toDTO(
            librosDTO,filtros.page,
            filtros.size,
            librosPage.metadata.first().total
        )

        //if (esHome) homeCacheRepository.save(HomeCache("home", resultado))

        return resultado
    }

    private fun calcularBibliokarma(libro: Libro, lector: Usuario, desde: LocalDate, hasta: LocalDate): Int {
        val puntosPorDias = ChronoUnit.DAYS.between(desde, hasta).toInt() + 1
        val puntosDias = puntosPorDias * 5
        val plus = libro.calcularPlus(lector)
        return puntosDias + plus
    }

    private fun esHome(filtros: FiltroLibroDTO): Boolean {
        return filtros.titulo.isNullOrBlank() &&
                filtros.isbn.isNullOrBlank() &&
                filtros.prestadoPorUsuario.isNullOrBlank() &&
                filtros.generos.isNullOrEmpty() &&
                filtros.paginasMin == null &&
                filtros.paginasMax == null &&
                filtros.direction == "desc" &&
                filtros.sortBy == "clickCount"
    }
    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////

    @Transactional
    fun crearLibro(libro: Libro, userId: Long) {
        libro.validar()
        libro.duenioId = userId
        libro.duenioNombre = usuarioService.getUsuarioPorId(userId).nombre
        libroRepository.save(libro)
    }

    @Transactional
    fun actualizarLibro(libro: Libro) {
        libro.validar()
        libroRepository.save(libro)
    }

    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////

    fun getLibrosDeDuenioPaginados(
        usuarioId: Long,
        page: Int,
        size: Int,
        sortBy: String,
        direction: String,
        estado: String,
    ): PageDTO<LibroUsuarioDTO> {
        usuarioService.getUsuarioPorId(usuarioId)

        val soloDisponible: Boolean? = when (estado.uppercase()) {
            "DISPONIBLE" -> true
            "PRESTADO" -> false
            else -> null // "TODOS"
        }

        val sortProperty = if (sortBy.lowercase() == "disponibilidad") "estaDisponible" else sortBy

        val sortOrder = Sort.Direction.fromString(direction)
        val pageable = PageRequest.of(page, size, Sort.by(sortOrder, sortProperty))

        val librosAggregate = libroRepository.findLibrosDeDuenioPaginados(
            usuarioId,
            soloDisponible,
            pageable.offset,
            pageable.pageSize,
            sortProperty,
            if (pageable.sort.first().direction == Sort.Direction.ASC) 1 else -1
        )

        val libros = librosAggregate.data

        val totalElements = librosAggregate.metadata.first().total

        val dtos = libros.map { proy ->
            LibroUsuarioDTO(
                id = proy.id,
                titulo = proy.titulo,
                imgUrl = proy.imgUrl,
                autor = proy.autor,
                genero = proy.genero,
                disponible = proy.estaDisponible,
                fechaAgregado = proy.fechaAgregado,
                clicks = proy.clickCount
            )
        }

        return PageMapper.toDTO(dtos, page, size, totalElements)
    }

    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////

    @Transactional(rollbackOn = [Exception::class])
    fun eliminarLibro(libroId: ObjectId) {
        val libro = obtenerActivoPorId(libroId)

        if (!estaDisponibleHoy(libroId)) throw BusinessException("No se puede eliminar el libro porque actualmente está prestado")

        if (tieneReservasFuturas(libroId)) throw BusinessException("No se puede eliminar el libro porque tiene reservas futuras")

        libro.activo = false

        libroRepository.save(libro)
    }

    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////

    private fun estaDisponibleHoy(libroId: ObjectId): Boolean {
        val hoy = LocalDate.now()
        return !reservaRepository.existsByLibroIdAndFechaDesdeLessThanEqualAndFechaHastaGreaterThanEqual(
            libroId, hoy, hoy
        )
    }

    private fun tieneReservasFuturas(libroId: ObjectId): Boolean = reservaRepository.existsByLibroIdAndFechaDesdeAfter(libroId, LocalDate.now())
}