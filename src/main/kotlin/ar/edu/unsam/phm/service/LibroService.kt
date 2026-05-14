package ar.edu.unsam.phm.service

import ar.edu.unsam.phm.domain.Libro
import ar.edu.unsam.phm.domain.Usuario
import ar.edu.unsam.phm.dto.FiltroLibroDTO
import ar.edu.unsam.phm.dto.LibroDTO
import ar.edu.unsam.phm.dto.LibroUsuarioDTO
import ar.edu.unsam.phm.dto.PageDTO
import ar.edu.unsam.phm.exception.BusinessException
import ar.edu.unsam.phm.exception.ElementDoesNotExistException
import ar.edu.unsam.phm.mapper.LibroMapper
import ar.edu.unsam.phm.repository.LibroRepository
import ar.edu.unsam.phm.repository.ReservaRepository
import ar.edu.unsam.phm.repository.UsuarioRepository
import ar.edu.unsam.phm.service.helpers.BibliokarmaCalculator
import jakarta.transaction.Transactional
import org.bson.types.ObjectId
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Sort
import org.springframework.stereotype.Service
import java.time.LocalDate
import java.time.temporal.ChronoUnit

@Service
class LibroService {
    @Autowired
    private lateinit var libroRepository: LibroRepository
    @Autowired
    private lateinit var usuarioRepository: UsuarioRepository
    @Autowired
    private lateinit var usuarioService: UsuarioService
    @Autowired
    private lateinit var reservaRepository: ReservaRepository

    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////

    fun obtenerActivoPorId(id: ObjectId): Libro = libroRepository.findByIdAndActivoTrue(id)
            .orElseThrow { ElementDoesNotExistException("Libro $id no encontrado") }

    fun obtenerLibroParaEdicion(id: ObjectId, userId: Long): Libro {
        val libro = obtenerActivoPorId(id)

        if (libro.duenioId != userId) throw BusinessException("No tenés permisos para editar este libro")

        return libro
    }

    fun obtenerLibroPorReservaId(reservaId: Long) = libroRepository.findLibroByReservaId(reservaId)
        .orElseThrow { ElementDoesNotExistException("Reserva $reservaId no encontrada") }

    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////

    fun buscarLibrosPaginados(filtros: FiltroLibroDTO, userId: Long): PageDTO<LibroDTO> {
        val lector = usuarioService.getUsuarioPorId(userId)


        var duenioIdFiltro: Long? = null
        if (!filtros.prestadoPorUsuario.isNullOrBlank()) {
            val usuario = usuarioRepository.findByNombreContainingIgnoreCase(filtros.prestadoPorUsuario)
            duenioIdFiltro = usuario?.id
        }


        val tituloQuery = if (filtros.titulo.isNullOrBlank()) ".*" else filtros.titulo
        val isbnQuery = if (filtros.isbn.isNullOrBlank()) ".*" else filtros.isbn


        val sortField = when (filtros.sortBy.lowercase()) {
            "autor" -> "autor"
            "titulo" -> "titulo"
            "duenionombre" -> "titulo"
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
                duenioIdFiltro,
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
                duenioIdFiltro,
                filtros.desde,
                filtros.hasta,
                pageRequest
            )
        }


        val duenioIds = librosPage.content.mapNotNull { it.duenioId }.distinct()
        val duenios = if (duenioIds.isNotEmpty()) {
            usuarioRepository.findAllById(duenioIds).associateBy { it.id }
        } else {
            emptyMap()
        }


        val librosDTO = librosPage.content.map { libro ->
            val duenioNombre = duenios[libro.duenioId]?.nombre ?: "Desconocido"
            val bibliokarma = calcularBibliokarma(libro, lector, filtros.desde, filtros.hasta)

            LibroMapper.toDTO(libro).copy(
                duenioNombre = duenioNombre,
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
        libroRepository.save(libro)
    }

    @Transactional
    fun actualizarLibro(libro: Libro) {
        libro.validar()
        libroRepository.save(libro)
    }

    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////
/*
    fun getLibrosDeDuenioPaginados(
        usuarioId: String,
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
                val pageable = PageRequest.of(
                    page,
                    size,
                    buildSortParaProjection(sortBy, direction)
                )

                val librosPage =
                    libroRepository.findTodosConDisponibilidadByDuenioId(usuarioId, hoy, pageable)

                toPageDTO(
                    librosPage.map { row ->
                        LibroUsuarioDTO(
                            id = row.id,
                            titulo = row.titulo,
                            imgUrl = row.imgUrl,
                            autor = row.autor,
                            genero = row.genero,
                            disponible = row.disponible,
                            fechaAgregado = row.fechaAgregado,
                        )
                    }
                )
            }
        }
    }

    private fun getPageLibrosPorEstado(
        usuarioId: Long,
        hoy: LocalDate,
        page: Int,
        size: Int,
        sortBy: String,
        direction: String,
        disponible: Boolean,
        query: (Long, LocalDate, Pageable) -> Page<Libro>
    ): PageDTO<LibroUsuarioDTO> {

        val pageable = PageRequest.of(
            page,
            size,
            buildSortParaLibro(sortBy, direction)
        )

        val librosPage = query(usuarioId, hoy, pageable)

        return toPageDTO(
            librosPage.map { libro ->
                libro.toLibroUsuarioDTO(disponible)
            }
        )
    }

    private fun Libro.toLibroUsuarioDTO(
        disponible: Boolean
    ): LibroUsuarioDTO {
        return LibroUsuarioDTO(
            id = this.id,
            titulo = this.titulo,
            imgUrl = this.imgUrl,
            autor = this.autor,
            genero = this.genero!!,
            disponible = disponible,
            fechaAgregado = this.fechaAgregado,
        )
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

    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////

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

        return Sort.by(sortDirection, property)
    }

    private fun buildSortParaProjection(sortBy: String, direction: String): Sort {
        val sortDirection = if (direction.equals("desc", ignoreCase = true)) {
            Sort.Direction.DESC
        } else {
            Sort.Direction.ASC
        }

        val property = when (sortBy.lowercase()) {
            "titulo" -> "titulo"
            "fechaagregado" -> "fechaAgregado"
            "disponibilidad" -> "disponible"
            else -> "fechaAgregado"
        }

        return Sort.by(sortDirection, property)
    }
 */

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

        val reservas = reservaRepository.findByLibroId(libroId)

        return reservas.none { it.seSuperponeConRango(hoy, hoy) }
    }

    private fun tieneReservasFuturas(libroId: ObjectId): Boolean = reservaRepository.findByLibroId(libroId).any { it.esFutura() }
}