package ar.edu.unsam.phm.service

import ar.edu.unsam.phm.domain.Libro
import ar.edu.unsam.phm.domain.Genero
import ar.edu.unsam.phm.domain.LibroRepository
import ar.edu.unsam.phm.dto.LibroDTO
import ar.edu.unsam.phm.dto.toDTO
import ar.edu.unsam.phm.exception.ElementDoesNotExistException
import org.springframework.stereotype.Service
import java.time.LocalDate

@Service
class LibroService (private val libroRepository: LibroRepository) {
    fun obtenerPorId(id: Int) : Libro {
        return libroRepository.getById(id) ?: throw ElementDoesNotExistException("Libro no encontrado")
    }

    fun crearLibro(libro: Libro) {
        libroRepository.create(libro)
    }

    fun actualizarLibro(libro: Libro) {
        libroRepository.update(libro)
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
    ): List<LibroDTO> {
        val generosEnum = generos?.mapNotNull { runCatching { Genero.valueOf(it) }.getOrNull() }
        return libroRepository.searchConFiltros(titulo, generosEnum, paginasMin, paginasMax, isbn, desde, hasta, prestadoPorUsuario)
            .map { it.toDTO() }
    }

    fun getById(id: Int): LibroDTO =
        libroRepository.getById(id)?.toDTO() ?: throw NoSuchElementException("Libro $id no encontrado")

}