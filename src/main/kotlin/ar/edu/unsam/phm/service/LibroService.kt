package ar.edu.unsam.phm.service

import ar.edu.unsam.phm.domain.Libro
import ar.edu.unsam.phm.domain.LibroRepository
import ar.edu.unsam.phm.domain.Usuario
import ar.edu.unsam.phm.dto.FiltroLibroDTO
import ar.edu.unsam.phm.dto.LibroDTO
import ar.edu.unsam.phm.dto.LibroUsuarioDTO
import ar.edu.unsam.phm.dto.PageDTO
import ar.edu.unsam.phm.exception.BusinessException
import ar.edu.unsam.phm.exception.ElementDoesNotExistException
import ar.edu.unsam.phm.mapper.LibroMapper
import jakarta.transaction.Transactional
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Sort
import org.springframework.stereotype.Service
import kotlin.jvm.optionals.getOrNull
import kotlin.math.ceil

@Service
class LibroService {
    @Autowired
    private lateinit var libroRepository: LibroRepository
    @Autowired
    private lateinit var reservaService: ReservaService
    @Autowired
    private lateinit var usuarioService: UsuarioService

    fun obtenerPorId(id: Long): Libro {
        val libro = libroRepository.findById(id.toLong()).getOrNull()
            ?: throw ElementDoesNotExistException("Libro $id no encontrado")
        return libro
    }

    fun obtenerLibroParaEdicion(id: Long, userId: Long): Libro {
        val libro: Libro = obtenerPorId(id)
        val usuario: Usuario = usuarioService.getUsuarioPorId(userId)

        if (libro.duenio?.id != usuario.id) {
            throw BusinessException("No tenés permisos para editar este libro")
        }

        return libro
    }

    //Ver Json view
    fun buscarLibrosPaginados(filtros: FiltroLibroDTO, userId: Long): PageDTO<LibroDTO> {
        //las validaciones podrían ir dentro del Filtro (no filtroDTO)
        val lector = usuarioService.getUsuarioPorId(userId)

        /*
        val librosOrdenados = libroRepository.searchLibrosPaginadosYOrdenados(
            filtros.titulo,
            filtros.generos,
            filtros.paginasMin,
            filtros.paginasMax,
            filtros.isbn,
            filtros.prestadoPorUsuario,
            { libro -> reservaService.libroEstaDisponible(libro, filtros.desde, filtros.hasta) },
            filtros.sortBy,
            filtros.direction
        )
         */

        val sort: Sort = if (filtros.direction.equals("desc", ignoreCase = true)) {
            Sort.by(Sort.Order.desc(filtros.sortBy))
        } else {
            Sort.by(Sort.Order.asc(filtros.sortBy))
        }

        val pageRequest: Pageable = PageRequest.of(filtros.page, filtros.size).sort(sort)

        val count = libroRepository.count().toInt()
        val librosOrdenadosPage = libroRepository.searchPagedAndOrdered(
            filtros.titulo,
            filtros.generos,
            filtros.paginasMin,
            filtros.paginasMax,
            filtros.isbn,
            pageRequest,
        ).toList()

        val librosOrdenadosList = librosOrdenadosPage.toList()

        val librosDTO = librosOrdenadosList.map {
            LibroMapper.toDTO(it, lector, filtros.desde, filtros.hasta)
        }

        return PageDTO(
            content = librosDTO,
            page = pageRequest.pageNumber,
            size = pageRequest.pageSize,
            totalElements = count,
            totalPages = ceil((count / pageRequest.pageSize).toDouble()).toInt(),
        )
    }

    @Transactional(rollbackOn = [Exception::class])
    fun crearLibro(libro: Libro) {
        libro.validar()
        libroRepository.save(libro)
    }

    @Transactional(rollbackOn = [Exception::class])
    fun actualizarLibro(libro: Libro) {
        libro.validar()
        libroRepository.save(libro)
    }

    fun getLibrosDeDuenioPaginados(
        usuarioId: Long,
        page: Int,
        size: Int,
        sortBy: String,
        direction: String,
        estado: String,
    ): PageDTO<LibroUsuarioDTO> {
        val duenio = usuarioService.getUsuarioPorId(usuarioId)

        val librosOrdenados = libroRepository.librosDeDuenioFiltradosYOrdenados(
            duenio,
            estado = estado,
            sortBy = sortBy,
            direction = direction
        )

        val totalElements = librosOrdenados.size
        val totalPages = if (totalElements == 0) 0 else (totalElements + size - 1) / size
        val fromIndex = page * size

        val content = if (fromIndex >= totalElements) {
            emptyList()
        } else {
            val toIndex = minOf(fromIndex + size, totalElements)
            librosOrdenados.subList(fromIndex, toIndex)
        }

        return PageDTO(
            content = content,
            page = page,
            size = size,
            totalElements = totalElements,
            totalPages = totalPages,
        )
    }

    @Transactional(rollbackOn = [Exception::class])
    fun eliminarLibro(idLibro : Long) {
        val libro = obtenerPorId(idLibro)

        if(!libro.estaDisponibleHoy()){
            throw BusinessException("No se puede eliminar el libro porque actualmente está prestado")
        }

        if(libro.tieneReservasFuturas()) {
            throw BusinessException("No se puede eliminar el libro porque tiene reservas futuras")
        }

        libroRepository.delete(libro)
    }
}