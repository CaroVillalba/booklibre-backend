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
import ar.edu.unsam.phm.service.helpers.BibliokarmaCalculator
import jakarta.transaction.Transactional
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Sort
import org.springframework.stereotype.Service
import java.time.LocalDate
import kotlin.jvm.optionals.getOrNull

@Service
class LibroService {
    @Autowired
    private lateinit var libroRepository: LibroRepository
    @Autowired
    private lateinit var reservaService: ReservaService //TODO: Ver que NO SE USA
    @Autowired
    private lateinit var reservaRepository: ReservaRepository
    @Autowired
    private lateinit var usuarioService: UsuarioService


    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////


    fun obtenerActivoPorId(id: Long): Libro {

        val libro = libroRepository.findByIdAndActivoTrue(id).getOrNull()
            ?: throw ElementDoesNotExistException("Libro $id no encontrado")

        return libro

    }

    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////

    fun obtenerLibroParaEdicion(id: Long, userId: Long): Libro {
        val libro: Libro = obtenerActivoPorId(id)
        val usuario: Usuario = usuarioService.getUsuarioPorId(userId)

        if (libro.duenio?.id != usuario.id) {
            throw BusinessException("No tenés permisos para editar este libro")
        }

        return libro
    }

    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////

    //Ver Json view
    fun buscarLibrosPaginados(filtros: FiltroLibroDTO, userId: Long): PageDTO<LibroDTO> {
        val lector = usuarioService.getUsuarioPorId(userId)
        val sortField = when (filtros.sortBy.lowercase()) {
            "duenionombre" -> "duenio.nombre"
            "autor" -> "autor"
            "titulo" -> "titulo"
            else -> "titulo"
        }
        val sort: Sort = if (filtros.direction.equals("desc", ignoreCase = true)) {
            Sort.by(Sort.Order.desc(sortField))
        } else {
            Sort.by(Sort.Order.asc(sortField))
        }
        val pageRequest: Pageable = PageRequest.of(filtros.page, filtros.size, sort)

        val librosPage = libroRepository.searchPagedAndOrdered(
            filtros.titulo,
            filtros.generos,
            filtros.paginasMin,
            filtros.paginasMax,
            filtros.isbn,
            filtros.prestadoPorUsuario,
            filtros.desde,
            filtros.hasta,
            pageRequest
        )
        val ids = librosPage.content.map { it.id!! }

        val reservasPorLibro = reservaRepository.countReservasTotales(ids)
            .associate { (id, count) ->
                id as Long to (count as Long).toInt()
            }

        val librosDTO = librosPage.content.map { libro ->

            val reservasTotales = reservasPorLibro[libro.id] ?: 0

            //metodo en el libro que traiga la cantidad de reservas @calculated
            val bibliokarma = BibliokarmaCalculator.calcular(
                libro,
                lector,
                reservasTotales,
                filtros.desde,
                filtros.hasta
            )

            LibroMapper.toDTO(libro)
                .copy(bibliokarma = bibliokarma)
        }
        return PageDTO(
            content = librosDTO,
            page = librosPage.number,
            size = librosPage.size,
            totalElements = librosPage.totalElements.toInt(),
            totalPages = librosPage.totalPages
        )
    }


    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////

    @Transactional(rollbackOn = [Exception::class])
    fun crearLibro(libro: Libro, userId: Long) {
        libro.validar()

        val duenio = usuarioService.getUsuarioPorId(userId)
        libro.duenio = duenio

        libroRepository.save(libro)
    }

    @Transactional(rollbackOn = [Exception::class])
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


    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////

    @Transactional(rollbackOn = [Exception::class])
    fun eliminarLibro(idLibro : Long) {
        val libro = obtenerActivoPorId(idLibro)

        if(!libro.estaDisponibleHoy()){
            throw BusinessException("No se puede eliminar el libro porque actualmente está prestado")
        }

        if(libro.tieneReservasFuturas()) {
            throw BusinessException("No se puede eliminar el libro porque tiene reservas futuras")
        }

        libro.activo = false
    }

    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////
}