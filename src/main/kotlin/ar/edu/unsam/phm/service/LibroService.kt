package ar.edu.unsam.phm.service

import ar.edu.unsam.phm.domain.Genero
import ar.edu.unsam.phm.domain.Libro
import ar.edu.unsam.phm.domain.LibroRepository
import ar.edu.unsam.phm.domain.ReservaRepository
import ar.edu.unsam.phm.dto.LibroUsuarioDTO
import ar.edu.unsam.phm.dto.PageDTO
import ar.edu.unsam.phm.exception.ElementDoesNotExistException
import org.springframework.stereotype.Service
import java.time.LocalDate

@Service
class LibroService(
    private val libroRepository: LibroRepository,
    private val reservaRepository: ReservaRepository
) {
    fun obtenerPorId(id: Int): Pair<Libro, Double> {
        val libro =libroRepository.getById(id)
            ?: throw ElementDoesNotExistException("Libro $id no encontrado")

        val rating = reservaRepository.ratingPromedio(libro)

        return Pair(libro,rating)
    }

    fun buscarLibros(
        titulo: String?,
        generos: List<String>?,
        paginasMin: Int?,
        paginasMax: Int?,
        isbn: String?,
        desde: LocalDate,
        hasta: LocalDate,
        prestadoPorUsuario: String?
    ): List<Pair<Libro, Double>> {
        val generosEnum = generos?.map { Genero.valueOf(it.uppercase()) }

        return libroRepository.searchConFiltros(titulo, generosEnum, paginasMin, paginasMax, isbn)
            // Disponibilidad: se consulta al ReservaRepository
            .filter { reservaRepository.libroEstaDisponible(it, desde, hasta) }
            // Filtro por nombre del usuario que lo tiene prestado
            .filter { libro ->
                prestadoPorUsuario.isNullOrBlank() || libro.duenio.nombre.contains(prestadoPorUsuario, ignoreCase = true)
            }
            .map { libro ->
                Pair(libro, reservaRepository.ratingPromedio(libro))
            }
    }

    fun crearLibro(libro: Libro) {
        libroRepository.create(libro)
    }

    fun actualizarLibro(libro: Libro) {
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
            val disponible = reservaRepository.libroEstaDisponible(libro, hoy,hoy)

            LibroUsuarioDTO(
                id=libro.id,
                disponible = disponible,
                titulo = libro.titulo,
                fechaAgregado = libro.fechaAgregado,
                autor = libro.autor,
                genero = libro.genero,
            )
        }

        val librosFiltrados = when (estado.uppercase()) {
            "DISPONIBLE"->librosConEstado.filter {it.disponible}
            "PRESTADO"-> librosConEstado.filter {!it.disponible}
            else -> librosConEstado
        }

        val librosOrdenados = when (sortBy.lowercase()) {
            "titulo" -> {
                if (direction.equals("desc", ignoreCase = true)) {
                    librosFiltrados.sortedByDescending { it.titulo.lowercase() }
                }else{
                    librosFiltrados.sortedBy { it.titulo.lowercase() }
                }
            }
            "disponibilidad" -> {
                if (direction.equals("desc", ignoreCase = true)) {
                    librosFiltrados.sortedByDescending { it.disponible }
                }else{
                    librosFiltrados.sortedBy { it.disponible }
                }
            }
            "fechaagregado" -> {
                if (direction.equals("desc", ignoreCase = true)) {
                    librosFiltrados.sortedByDescending { it.fechaAgregado }
                }else{
                    librosFiltrados.sortedBy { it.fechaAgregado }
                }
            }
            else -> {
                if (direction.equals("desc", ignoreCase = true)) {
                    librosFiltrados.sortedByDescending { it.fechaAgregado }
                }else{
                    librosFiltrados.sortedBy { it.fechaAgregado }
                }
            }
        }
        val totalElements = librosOrdenados.size
        val totalPages = if(totalElements==0) 0 else (totalElements + size - 1) / size
        val fromIndex = page * size
        val content = if(fromIndex>=totalElements) {
            emptyList()
        } else{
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

}