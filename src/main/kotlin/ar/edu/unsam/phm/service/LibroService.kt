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

        analyticsService.logDetalleLibroClick(lector,libro)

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
        val esHome = esHome(filtros)

        if (esHome) {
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
            else -> "titulo"
        }

        val direction = if (filtros.direction.equals("desc", ignoreCase = true)) {
            Sort.Direction.DESC
        } else {
            Sort.Direction.ASC
        }

        val sort = Sort.by(direction, sortField).and(Sort.by(Sort.Direction.ASC, "_id"))
        val pageRequest = PageRequest.of(filtros.page, filtros.size, sort)

        val librosPage = if (filtros.generos.isNullOrEmpty()) {
            libroRepository.searchPagedWithoutGeneros(
                tituloQuery,
                filtros.paginasMin,
                filtros.paginasMax,
                isbnQuery,
                duenioNombreFiltro,
                filtros.desde,
                filtros.hasta,
                pageRequest
            )
        } else {
            libroRepository.searchPagedWithGeneros(
                tituloQuery,
                filtros.generos,
                filtros.paginasMin,
                filtros.paginasMax,
                isbnQuery,
                duenioNombreFiltro,
                filtros.desde,
                filtros.hasta,
                pageRequest
            )
        }

        val librosDTO = librosPage.content.map { libro ->
            val bibliokarma = calcularBibliokarma(libro, lector, filtros.desde, filtros.hasta)

            LibroMapper.toDTO(libro).copy(
                bibliokarma = bibliokarma
            )
        }

        val resultado = PageDTO(
            content = librosDTO,
            page = librosPage.number,
            size = librosPage.size,
            totalElements = librosPage.totalElements.toInt(),
            totalPages = librosPage.totalPages
        )

        if (esHome) homeCacheRepository.save(HomeCache("home", resultado))

        return resultado
    }

    private fun calcularBibliokarma(libro: Libro, lector: Usuario, desde: LocalDate, hasta: LocalDate): Int {
        val puntosPorDias = ChronoUnit.DAYS.between(desde, hasta).toInt() + 1
        val puntosDias = puntosPorDias * 5
        val plus = libro.calcularPlus(lector)
        return puntosDias + plus
    }

    private fun esHome(filtros: FiltroLibroDTO): Boolean {
        return filtros.titulo.isNullOrBlank() && filtros.isbn.isNullOrBlank() && filtros.prestadoPorUsuario.isNullOrBlank() && filtros.generos.isNullOrEmpty() && filtros.paginasMin == null && filtros.paginasMax == null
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

        val totalPages =
            if (totalElements == 0L) 0
            else ((totalElements + size - 1) / size).toInt()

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

        return PageDTO(
            content = dtos,
            page = page,
            size = size,
            totalElements = totalElements.toInt(),
            totalPages = totalPages
        )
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