package ar.edu.unsam.phm.service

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
import ar.edu.unsam.phm.repository.LibroRepository
import ar.edu.unsam.phm.repository.ReservaRepository
import ar.edu.unsam.phm.repository.UsuarioRepository
import ar.edu.unsam.phm.repository.projections.LibroClicksDecorator
import ar.edu.unsam.phm.repository.projections.LibrosPaginadosClicks
import ar.edu.unsam.phm.service.helpers.BibliokarmaCalculator
import jakarta.transaction.Transactional
import org.bson.types.ObjectId
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.data.mongodb.core.MongoTemplate
import org.springframework.stereotype.Service
import java.time.LocalDate

import kotlin.math.ceil
import java.time.temporal.ChronoUnit
import kotlin.math.floor


@Service
class LibroService {
    @Autowired
    private lateinit var analyticsService: AnalyticsService

    @Autowired
    private lateinit var libroRepository: LibroRepository
    @Autowired
    private lateinit var usuarioRepository: UsuarioRepository
    @Autowired
    private lateinit var usuarioService: UsuarioService
    @Autowired
    private lateinit var reservaRepository: ReservaRepository
    @Autowired
    private lateinit var mongoTemplate: MongoTemplate

    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////

    fun obtenerActivoPorId(id: ObjectId): Libro = libroRepository.findByIdAndActivoTrue(id)
            .orElseThrow { ElementDoesNotExistException("Libro $id no encontrado") }

    fun obtenerLibroParaEdicion(id: ObjectId, userId: Long): Libro {
        val libro = obtenerActivoPorId(id)

        if (libro.duenioId != userId) throw BusinessException("No tenés permisos para editar este libro")

        return libro
    }
    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////

    fun obtenerDetalle(id: ObjectId,userId: Long,desde: LocalDate?, hasta: LocalDate?): LibroDetalleDTO {
        val libro = obtenerActivoPorId(id)
        val lector = usuarioService.getUsuarioPorId(libro.duenioId!!)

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

        val sort = Sort.by(direction, sortField)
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

        return PageDTO(
            content = librosDTO,
            page = librosPage.number,
            size = librosPage.size,
            totalElements = librosPage.totalElements.toInt(),
            totalPages = librosPage.totalPages
        )
    }

    private fun calcularBibliokarma(libro: Libro, lector: Usuario, desde: LocalDate, hasta: LocalDate): Int {
        val puntosPorDias = ChronoUnit.DAYS.between(desde, hasta).toInt() + 1
        val puntosDias = puntosPorDias * 5
        val plus = libro.calcularPlus(lector)
        return puntosDias + plus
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
        val hoy = LocalDate.now()

        return when (estado.uppercase()) {
            "DISPONIBLE" -> getPageLibrosPorEstado(
                usuarioId = usuarioId,
                hoy = hoy,
                page = page,
                size = size,
                sortBy = sortBy,
                direction = direction,
                disponible = true,
                query = libroRepository::findDisponiblesByDuenioId
            )

            "PRESTADO" -> getPageLibrosPorEstado(
                usuarioId = usuarioId,
                hoy = hoy,
                page = page,
                size = size,
                sortBy = sortBy,
                direction = direction,
                disponible = false,
                query = libroRepository::findPrestadosByDuenioId
            )

            else -> {
                if (sortBy.lowercase() == "disponibilidad") {
                    val totalDisponibles = libroRepository.countDisponiblesByDuenioId(usuarioId, hoy)
                    val totalPrestados = libroRepository.countPrestadosByDuenioId(usuarioId, hoy)

                    if (direction.equals("desc", ignoreCase = true)) {

                        buildMergedPage(
                            usuarioId, hoy, page, size, sortBy, direction,
                            totalFirst = totalDisponibles,
                            totalSecond = totalPrestados,
                            firstQuery = libroRepository::findDisponiblesByDuenioId,
                            secondQuery = libroRepository::findPrestadosByDuenioId,
                            firstDisponible = true,
                            secondDisponible = false
                        )
                    } else {

                        buildMergedPage(
                            usuarioId, hoy, page, size, sortBy, direction,
                            totalFirst = totalPrestados,
                            totalSecond = totalDisponibles,
                            firstQuery = libroRepository::findPrestadosByDuenioId,
                            secondQuery = libroRepository::findDisponiblesByDuenioId,
                            firstDisponible = false,
                            secondDisponible = true
                        )
                    }
                } else {

                    val pageable = PageRequest.of(
                        page,
                        size,
                        buildSortParaLibro(sortBy, direction)  // ← cambiás buildSortParaProjection por buildSortParaLibro
                    )

                    val librosAggregate = libroRepository.findTodosByDuenioId(
                        usuarioId,
                        pageable.offset,
                        pageable.pageSize.toLong(),
                        pageable.sort.first().property,
                        if (pageable.sort.first().direction == Sort.Direction.ASC) 1 else -1
                    )
                    val librosTotal = librosAggregate.metadata.first().total
                    val librosPage = librosAggregate.data

                    PageDTO(
                        librosPage.map { it.toLibroUsuarioDTO(it.libro.estaDisponible(hoy)) },
                        pageable.pageNumber,
                        pageable.pageSize,
                        librosTotal.toInt(),
                        floor(librosTotal.toDouble()/pageable.pageNumber).toInt()
                    )
                }
            }
        }
    }





    // TODO: UNA VEZ REFACTORIZADO EL METODO DE ARRIBA, VER SI ESTOS METODOS TODAVIA SE USAN
    private fun getPageLibrosPorEstado(
        usuarioId: Long,
        hoy: LocalDate,
        page: Int,
        size: Int,
        sortBy: String,
        direction: String,
        disponible: Boolean,
        query: (Long, LocalDate, Long, Long, String, Int) -> LibrosPaginadosClicks
    ): PageDTO<LibroUsuarioDTO> {
        val pageable = PageRequest.of(
            page,
            size,
            buildSortParaLibro(sortBy, direction)
        )

        val librosAggregate = query(
            usuarioId,
            hoy,
            pageable.offset,
            pageable.pageSize.toLong(),
            pageable.sort.first().property,
            if (pageable.sort.first().direction == Sort.Direction.ASC) 1 else -1
        )
        val librosTotal = librosAggregate.metadata.first().total
        val librosPage = librosAggregate.data

        return PageDTO(
            librosPage.map { it.toLibroUsuarioDTO(disponible) },
            page,
            size,
            librosTotal.toInt(),
            floor(librosTotal.toDouble()/pageable.pageNumber).toInt()
        )
    }

    private fun buildMergedPage(
        usuarioId: Long,
        hoy: LocalDate,
        page: Int,
        size: Int,
        sortBy: String,
        direction: String,
        totalFirst: Long,
        totalSecond: Long,
        firstQuery: (Long, LocalDate, Long, Long, String, Int) -> LibrosPaginadosClicks,
        secondQuery: (Long, LocalDate, Long, Long, String, Int) -> LibrosPaginadosClicks,
        firstDisponible: Boolean,
        secondDisponible: Boolean,
    ): PageDTO<LibroUsuarioDTO> {
        val offset = (page * size).toLong()
        val results = mutableListOf<LibroUsuarioDTO>()
        val sort = buildSortParaLibro(sortBy, direction)

        val firstTake = maxOf(0L, minOf(size.toLong(), totalFirst - offset))
        if (firstTake > 0) {
            val firstPage = PageRequest.of((offset / size).toInt(), size, sort)

            val firstAggregate = firstQuery(
                usuarioId,
                hoy,
                firstPage.offset,
                firstPage.pageSize.toLong(),
                firstPage.sort.first().property,
                if (firstPage.sort.first().direction == Sort.Direction.ASC) 1 else -1
            )
            val firstLibros = firstAggregate.data
            val firstTotal = firstAggregate.metadata.first().total

            firstLibros.take(firstTake.toInt())
                .mapTo(results) { it.toLibroUsuarioDTO(firstDisponible) }
        }



        val remaining = size - results.size
        if (remaining > 0) {
            val secondOffset = maxOf(0L, offset - totalFirst)
            val secondPage = PageRequest.of((secondOffset / size).toInt(), size, sort)
            val secondAggregate = secondQuery(
                usuarioId,
                hoy,
                secondPage.offset,
                secondPage.pageSize.toLong(),
                secondPage.sort.first().property,
                if (secondPage.sort.first().direction == Sort.Direction.ASC) 1 else -1
            )
            val secondLibros = secondAggregate.data
            val secondTotal = secondAggregate.metadata.first().total

            secondLibros.take(remaining)
                .mapTo(results) { it.toLibroUsuarioDTO(secondDisponible) }
        }

        return PageDTO(
            content = results,
            page = page,
            size = size,
            totalElements = (totalFirst + totalSecond).toInt(),
            totalPages = ceil((totalFirst + totalSecond) / size.toDouble()).toInt()
        )
    }

    private fun LibroClicksDecorator.toLibroUsuarioDTO(
        disponible: Boolean
    ): LibroUsuarioDTO {
        return LibroUsuarioDTO(
            id = this.libro.id,
            titulo = this.libro.titulo,
            imgUrl = this.libro.imgUrl,
            autor = this.libro.autor,
            genero = this.libro.genero,
            disponible = disponible,
            fechaAgregado = this.libro.fechaAgregado,
            clicks = this.clickCount
        )
    }

    private fun Libro.estaDisponible(hoy: LocalDate): Boolean {
        return reservas.none {
            !hoy.isBefore(it.fechaDesde) &&
                    !hoy.isAfter(it.fechaHasta)
        }
    }

    private fun <T> toPageDTO(page: Page<T>): PageDTO<T> {
        return PageDTO(
            content = page.content,
            page = page.number,
            size = page.size,
            totalElements = page.totalElements.toInt(),
            totalPages = page.totalPages,
        )
    }

    private fun <T> listToPageDTO(
        list: List<T>,
        page: Int,
        size: Int,
        totalElements: Int,
        totalPages: Int
    ): PageDTO<T> = PageDTO(
        content = list,
        page = page,
        size = size,
        totalElements = totalElements,
        totalPages = totalPages
    )

    private fun buildSortParaLibro(sortBy: String, direction: String): Sort {
        val sortDirection = if (direction.equals("desc", ignoreCase = true)) {
            Sort.Direction.DESC
        } else {
            Sort.Direction.ASC
        }

        val property = when (sortBy.lowercase()) {
            "titulo" -> "titulo"
            "fechaagregado" -> "fechaAgregado"
            else -> "fechaAgregado"
        }

        return Sort.by(
            Sort.Order(sortDirection, property),
            Sort.Order(Sort.Direction.ASC, "_id")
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