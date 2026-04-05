package ar.edu.unsam.phm.service

import ar.edu.unsam.phm.domain.Genero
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
import org.springframework.stereotype.Service
import java.time.LocalDate

@Service
class LibroService(
    private val libroRepository: LibroRepository,
    private val reservaService: ReservaService,
    private val usuarioService: UsuarioService
) {

    fun obtenerPorId(id: Int): Libro {
        val libro = libroRepository.getById(id)
            ?: throw ElementDoesNotExistException("Libro $id no encontrado")
        return libro
    }


    fun getLectorActual(userId: Int): Usuario {
        return usuarioService.getUsuarioPorId(userId)
    }

    fun obtenerLibroParaEdicion(id: Int, userId: Int): Libro {
        val libro = obtenerPorId(id)
        val usuario = getLectorActual(userId)

        if (libro.duenio?.id != usuario.id) {
            throw BusinessException("No tenés permisos para editar este libro")
        }

        return libro
    }

    //Ver Json view

    fun buscarLibrosPaginados(filtros: FiltroLibroDTO, userId: Int): PageDTO<LibroDTO> {
        //las validaciones podrían ir dentro del Filtro (no filtroDTO)
        val generosEnum = filtros.generos?.map { Genero.valueOf(it.uppercase()) }//se puede mapear derecho con jackson
        val lector = getLectorActual(userId)

        val librosOrdenados = libroRepository.searchLibrosPaginadosYOrdenados(
            filtros.titulo,
            generosEnum,
            filtros.paginasMin,
            filtros.paginasMax,
            filtros.isbn,
            filtros.prestadoPorUsuario,
            { libro -> reservaService.libroEstaDisponible(libro, filtros.desde, filtros.hasta) },
            filtros.sortBy,
            filtros.direction
        )

        val librosDTO = librosOrdenados.map {
            LibroMapper.toDTO(it, lector, filtros.desde, filtros.hasta)
        }

        return paginarLibros(librosDTO, filtros.page, filtros.size)
    }

    private fun paginarLibros(libros: List<LibroDTO>, page: Int, size: Int): PageDTO<LibroDTO> {
        val totalElements = libros.size
        val totalPages = if (totalElements == 0) 0 else (totalElements + size - 1) / size
        val fromIndex = page * size

        val content = if (fromIndex >= totalElements) {
            emptyList()
        } else {
            val toIndex = minOf(fromIndex + size, totalElements)
            libros.subList(fromIndex, toIndex)
        }

        return PageDTO(
            content = content,
            page = page,
            size = size,
            totalElements = totalElements,
            totalPages = totalPages
        )
    }

    ///////////////////////////////////////////////////////////////////////////////////////////////////////////


    fun crearLibro(libro: Libro) {
        validar(libro)
        libroRepository.create(libro)
    }

    fun actualizarLibro(libro: Libro) {
        validar(libro)
        libroRepository.update(libro)
    }


    ///////////////////////////////////////////////////////////////////////////////////////////////////////////

    fun getLibrosDeDuenioPaginados(
        usuarioId: Int,
        page: Int,
        size: Int,
        sortBy: String,
        direction: String,
        estado: String,
    ): PageDTO<LibroUsuarioDTO> {
        val librosOrdenados = libroRepository.librosDeDuenioFiltradosYOrdenados(
            usuarioId = usuarioId,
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

    private fun validar(libro: Libro) {
        if (libro.titulo.isBlank()) throw BusinessException("El título es obligatorio")
        if (libro.autor.isBlank()) throw BusinessException("El autor es obligatorio")
        if (libro.isbn13.length != 13 || !libro.isbn13.all { it.isDigit() }) {
            throw BusinessException("El ISBN13 debe tener exactamente 13 dígitos numéricos")
        }
        if (libro.cantidadPaginas <= 0) {
            throw BusinessException("La cantidad de páginas debe ser mayor a 0")
        }
        if (libro.imgUrl.isBlank()) throw BusinessException("La URL de la imagen es obligatoria")
        if (libro.editorial.isBlank()) throw BusinessException("La editorial es obligatoria")
        if (libro.fechaPublicacion.isAfter(LocalDate.now())) {
            throw BusinessException("La fecha de publicación no puede ser posterior a hoy")
        }
    }

    fun eliminarLibro(idLibro : Int) {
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