package ar.edu.unsam.phm.service

import ar.edu.unsam.phm.domain.Genero
import ar.edu.unsam.phm.domain.Libro
import ar.edu.unsam.phm.domain.LibroRepository
import ar.edu.unsam.phm.domain.ReservaRepository
import ar.edu.unsam.phm.domain.Usuario
import ar.edu.unsam.phm.dto.FiltroLibroDTO
import ar.edu.unsam.phm.domain.UsuarioRepository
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

    // TODO: reemplazar esta función por la versión con auth cuando esté implementada.
    // La versión futura debería leer el usuario de la sesión HTTP, por ejemplo:
    //
    // fun getLectorActual(request: HttpServletRequest): Usuario {
    //     val userId = request.session.getAttribute("userId") as? Int
    //         ?: throw ElementDoesNotExistException("No hay sesión activa")
    //     return usuarioRepository.getById(userId)
    //         ?: throw ElementDoesNotExistException("Usuario de sesión no encontrado")
    // }
    //
    // Al migrar, reemplazá las llamadas a getLectorActual() en buscarLibros() y en
    // LibroController por getLectorActual(request), inyectando HttpServletRequest.
    fun getLectorActual(): Usuario =
        usuarioService.getUsuarioPorId(1)

    fun buscarLibrosPaginados(filtros: FiltroLibroDTO): PageDTO<LibroDTO> {
        val generosEnum = filtros.generos?.map { Genero.valueOf(it.uppercase()) }
        val lector = getLectorActual()

        // 1. Obtener libros filtrados (delegado al repositorio)
        val librosFiltrados = libroRepository.searchConFiltros(
            filtros.titulo,
            generosEnum,
            filtros.paginasMin,
            filtros.paginasMax,
            filtros.isbn,
            filtros.prestadoPorUsuario
        ) { libro -> reservaService.libroEstaDisponible(libro, filtros.desde, filtros.hasta) }

        // 2. Convertir a DTOs (necesario para ordenar por rating)
        val librosDTO = librosFiltrados.map {
            LibroMapper.toDTO(it, lector, filtros.desde, filtros.hasta)
        }

        // 3. Ordenar (lógica de ordenamiento en el Service)
        val librosOrdenados = ordenarLibros(librosDTO, filtros.sortBy, filtros.direction)

        // 4. Paginar (lógica de paginación en el Service)
        return paginarLibros(librosOrdenados, filtros.page, filtros.size)
    }

    private fun ordenarLibros(libros: List<LibroDTO>, sortBy: String, direction: String): List<LibroDTO> {
        val comparator: Comparator<LibroDTO> = when (sortBy.lowercase()) {
            "titulo" -> compareBy { it.titulo.lowercase() }
            "autor" -> compareBy { it.autor.lowercase() }
            "duenionombre" -> compareBy { it.duenioNombre.lowercase() }
            /*"rating" -> compareBy(nullsLast()) { it.rating }*/
            else -> compareBy { it.titulo.lowercase() }
        }

        return if (direction.equals("desc", ignoreCase = true)) {
            libros.sortedWith(comparator.reversed())
        } else {
            libros.sortedWith(comparator)
        }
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

    fun crearLibro(libro: Libro) {
        validar(libro)
        libroRepository.create(libro)
    }

    fun actualizarLibro(libro: Libro) {
        validar(libro)
        libroRepository.update(libro)
    }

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

        val libroExistente = libroRepository.getAll().find { it.isbn13 == libro.isbn13 && it.id != libro.id }
        if (libroExistente != null) {
            throw BusinessException("Ya existe un libro con el ISBN ${libro.isbn13}")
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