package ar.edu.unsam.phm.service

import ar.edu.unsam.phm.domain.EstadoLibro
import ar.edu.unsam.phm.domain.Genero
import ar.edu.unsam.phm.domain.Idioma
import ar.edu.unsam.phm.domain.Libro
import ar.edu.unsam.phm.domain.LibroCache
import ar.edu.unsam.phm.domain.LibroColeccionable
import ar.edu.unsam.phm.domain.LibroComun
import ar.edu.unsam.phm.domain.LibroConDedicatoria
import ar.edu.unsam.phm.domain.LibroEstado
import ar.edu.unsam.phm.domain.Usuario
import ar.edu.unsam.phm.dto.EstadoCatalogoKPI
import ar.edu.unsam.phm.dto.FiltroLibroDTO
import ar.edu.unsam.phm.dto.LibroDTO
import ar.edu.unsam.phm.dto.LibroDetalleDTO
import ar.edu.unsam.phm.dto.LibroFormDTO
import ar.edu.unsam.phm.dto.LibroUsuarioDTO
import ar.edu.unsam.phm.dto.PageDTO
import ar.edu.unsam.phm.dto.PromedioPorTipoDTO
import ar.edu.unsam.phm.exception.BusinessException
import ar.edu.unsam.phm.exception.ElementDoesNotExistException
import ar.edu.unsam.phm.mapper.LibroMapper
import ar.edu.unsam.phm.mapper.PageMapper
import ar.edu.unsam.phm.repository.LibroCacheRepository
import ar.edu.unsam.phm.repository.LibroEstadoRepository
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
    private lateinit var rankingService: RankingService

    @Autowired
    private lateinit var reservaRepository: ReservaRepository

    @Autowired
    private lateinit var libroCacheRepository: LibroCacheRepository

    @Autowired
    private lateinit var libroEstadoRepository: LibroEstadoRepository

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

        //Loguea el click
        analyticsService.logDetalleLibroClick(lector, libro)
        rankingService.registrarClick(id.toHexString())

        // Resto de calculos
        val fechaDesde = desde ?: LocalDate.now()
        val fechaHasta = hasta ?: fechaDesde.plusDays(1)

        val bibliokarmaCalculado = BibliokarmaCalculator.calcular(libro, lector, fechaDesde, fechaHasta)

        return LibroMapper.toDetalleDTO(libro).copy(bibliokarma = bibliokarmaCalculado)
    }

    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////

    fun obtenerLibrosPopulares(userId: Long): List<LibroDTO> {
        val lector = usuarioService.getUsuarioPorId(userId)
        val hoy = LocalDate.now()

        // CACHE HIT
        val cacheados = obtenerLibrosDeCache(rankingService.top10(), lector, hoy)
        if (cacheados.size >= 6) return cacheados.take(6)

        // CACHE MISS
        val faltan = 6 - cacheados.size
        val nuevos = obtenerYProcesarLibrosDeMongo(cacheados.map { it.id }.toSet(), faltan, lector, hoy)

        return (cacheados + nuevos).take(6)
    }

    private fun obtenerLibrosDeCache(topIds: List<String>, lector: Usuario, hoy: LocalDate): List<LibroDTO> {
        return topIds.mapNotNull { id ->
            libroCacheRepository.findById(id).orElse(null)?.libro?.apply {
                this.id = id
                this.bibliokarma = BibliokarmaCalculator.calcular(this, lector, hoy, hoy)
            }
        }
    }

    private fun obtenerYProcesarLibrosDeMongo(
        idsCacheados: Set<String>,
        faltan: Int,
        lector: Usuario,
        hoy: LocalDate
    ): List<LibroDTO> {
        val librosMongo =
            libroRepository.searchPaged("", listOf(), null, null, "", "", hoy, hoy, false, 0, 6, "clickCount", -1).data

        val filtrados = librosMongo
            .filter { it.id!!.toHexString() !in idsCacheados }
            .take(faltan)

        if (filtrados.isEmpty()) return emptyList()

        val clicksPorLibro = obtenerMapaDeClicks(filtrados)

        val librosDTO = filtrados.map { libro ->
            mapearLibroMongoADTO(libro, clicksPorLibro, lector, hoy)
        }

        libroCacheRepository.saveAll(librosDTO.map { LibroCache(it.id, it) })

        return librosDTO
    }

    private fun obtenerMapaDeClicks(libros: List<Libro>): Map<String, Int> {
        val clickCounts = libroRepository.obtenerClicks(libros.map { it.id!! })
        return clickCounts.associate { it._id.toHexString() to it.cantidadClicks.toInt() }
    }

    private fun mapearLibroMongoADTO(
        libro: Libro,
        clicksPorLibro: Map<String, Int>,
        lector: Usuario,
        hoy: LocalDate
    ): LibroDTO {
        val libroId = libro.id!!.toHexString()
        val score = (clicksPorLibro[libroId] ?: 0).toDouble()

        rankingService.actualizarScore(libroId, score)

        return LibroMapper.toDTO(libro).apply {
            cantidadDeReservas = libro.cantidadDeReservas
            bibliokarma = BibliokarmaCalculator.calcular(this, lector, hoy, hoy)
        }
    }

    fun buscarLibrosPaginados(filtros: FiltroLibroDTO, userId: Long): PageDTO<LibroDTO> {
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

        val direction =
            if (filtros.direction.equals("desc", ignoreCase = true)) Sort.Direction.DESC else Sort.Direction.ASC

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
            val bibliokarma = BibliokarmaCalculator.calcular(libro, lector, filtros.desde, filtros.hasta)

            LibroMapper.toDTO(libro).apply { this.bibliokarma = bibliokarma }
        }

        libroCacheRepository.saveAll(librosDTO.map { LibroCache(it.id, it) })

        val resultado = PageMapper.toDTO(
            librosDTO, filtros.page,
            filtros.size,
            librosPage.metadata.first().total
        )

        return resultado
    }
    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////

    @Transactional
    fun crearLibro(libro: LibroFormDTO, userId: Long) {
        val libroInstancia = when (libro.tipo) {
            "DEDICATORIA" -> LibroConDedicatoria(
                libro.imgUrl,
                libro.titulo,
                libro.descripcion,
                Genero.valueOf(libro.genero),
                libro.autor,
                libro.cantidadPaginas,
                libro.isbn13,
                Idioma.valueOf(libro.idioma),
                libro.editorial,
                libro.fechaPublicacion,
                EstadoLibro.valueOf(libro.estado),
                userId,
                usuarioService.getUsuarioPorId(userId).nombre
            )

            "COLECCIONABLE" -> LibroColeccionable(
                libro.imgUrl,
                libro.titulo,
                libro.descripcion,
                Genero.valueOf(libro.genero),
                libro.autor,
                libro.cantidadPaginas,
                libro.isbn13,
                Idioma.valueOf(libro.idioma),
                libro.editorial,
                libro.fechaPublicacion,
                EstadoLibro.valueOf(libro.estado),
                userId,
                usuarioService.getUsuarioPorId(userId).nombre
            )

            else -> LibroComun(
                libro.imgUrl,
                libro.titulo,
                libro.descripcion,
                Genero.valueOf(libro.genero),
                libro.autor,
                libro.cantidadPaginas,
                libro.isbn13,
                Idioma.valueOf(libro.idioma),
                libro.editorial,
                libro.fechaPublicacion,
                EstadoLibro.valueOf(libro.estado),
                userId,
                usuarioService.getUsuarioPorId(userId).nombre
            )
        }

        libroInstancia.validar()
        val libroGuardado = libroRepository.save(libroInstancia)
        libroEstadoRepository.save(LibroEstado(mongoId = libroGuardado.id!!))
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

        val libroEstado = libroEstadoRepository.findByMongoId(libroId)
        libroEstado?.let {
            it.activo = false
            libroEstadoRepository.save(it)
        }
    }

    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////

    private fun estaDisponibleHoy(libroId: ObjectId): Boolean {
        val hoy = LocalDate.now()
        return !reservaRepository.existsByLibroIdAndFechaDesdeLessThanEqualAndFechaHastaGreaterThanEqual(
            libroId, hoy, hoy
        )
    }

    private fun tieneReservasFuturas(libroId: ObjectId): Boolean =
        reservaRepository.existsByLibroIdAndFechaDesdeAfter(libroId, LocalDate.now())


    fun getEstadoCatalogo(): EstadoCatalogoKPI {
        val proj = libroEstadoRepository.getEstadoCatalogo(LocalDate.now())
        return EstadoCatalogoKPI(
            total = proj.getTotal() ?: 0,
            prestados = proj.getPrestados() ?: 0,
            disponiblesNuncaReservados = proj.getDisponiblesNuncaReservados() ?: 0,
            disponiblesReservadosAFuturo = proj.getDisponiblesReservadosAFuturo() ?: 0,
            disponiblesDevueltos = proj.getDisponiblesDevueltos() ?: 0
        )
    }
}