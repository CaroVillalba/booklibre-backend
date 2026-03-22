package ar.edu.unsam.phm.service

import ar.edu.unsam.phm.domain.Genero
import ar.edu.unsam.phm.domain.Libro
import ar.edu.unsam.phm.domain.LibroRepository
import ar.edu.unsam.phm.domain.ReservaRepository
import ar.edu.unsam.phm.domain.Usuario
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
    private val reservaRepository: ReservaRepository,
    private val usuarioRepository: UsuarioRepository
) {
    fun obtenerPorId(id: Int): Pair<Libro, Double> {
        val libro =libroRepository.getById(id)
            ?: throw ElementDoesNotExistException("Libro $id no encontrado")

        val rating = reservaRepository.ratingPromedio(libro)

        return Pair(libro,rating)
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
        usuarioRepository.getById(1)
            ?: throw ElementDoesNotExistException("Usuario hardcodeado id=1 no encontrado")

    fun buscarLibros(
        titulo: String?,
        generos: List<String>?,
        paginasMin: Int?,
        paginasMax: Int?,
        isbn: String?,
        desde: LocalDate,
        hasta: LocalDate,
        prestadoPorUsuario: String?
    ): List<Libro> {
        val generosEnum = generos?.map { Genero.valueOf(it.uppercase()) }

        val libros = libroRepository.searchConFiltros(
            titulo, generosEnum, paginasMin, paginasMax, isbn,
            desde, hasta, prestadoPorUsuario, reservaRepository
        )

        libros.forEach { it.rating = reservaRepository.ratingPromedio(it) }

        return libros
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
    ): PageDTO<LibroUsuarioDTO>{
        val hoy = LocalDate.now()

        val librosConEstado = libroRepository.librosDeDuenio(usuarioId).map { libro ->
            val disponible = reservaRepository.libroEstaDisponible(libro, hoy, hoy)

            LibroUsuarioDTO(
                id=libro.id,
                disponible = disponible,
                titulo = libro.titulo,
                imgUrl = libro.imgUrl,
                fechaAgregado = libro.fechaAgregado,
                autor = libro.autor,
                genero = libro.genero,
            )
        }

        val librosFiltrados = when (estado.uppercase()) {
            "DISPONIBLE" -> librosConEstado.filter { it.disponible }
            "PRESTADO" -> librosConEstado.filter { !it.disponible }
            else -> librosConEstado
        }

        val librosOrdenados = when (sortBy.lowercase()) {
            "titulo" -> {
                if (direction.equals("desc", ignoreCase = true)) {
                    librosFiltrados.sortedByDescending { it.titulo.lowercase() }
                } else {
                    librosFiltrados.sortedBy { it.titulo.lowercase() }
                }
            }
            "disponibilidad" -> {
                if (direction.equals("desc", ignoreCase = true)) {
                    librosFiltrados.sortedByDescending { it.disponible }
                } else {
                    librosFiltrados.sortedBy { it.disponible }
                }
            }
            "fechaagregado" -> {
                if (direction.equals("desc", ignoreCase = true)) {
                    librosFiltrados.sortedByDescending { it.fechaAgregado }
                } else {
                    librosFiltrados.sortedBy { it.fechaAgregado }
                }
            }
            else -> {
                if (direction.equals("desc", ignoreCase = true)) {
                    librosFiltrados.sortedByDescending { it.fechaAgregado }
                } else {
                    librosFiltrados.sortedBy { it.fechaAgregado }
                }
            }
        }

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
}