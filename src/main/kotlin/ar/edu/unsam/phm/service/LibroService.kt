package ar.edu.unsam.phm.service

import ar.edu.unsam.phm.domain.Libro
import ar.edu.unsam.phm.domain.LibroRepository
import ar.edu.unsam.phm.exception.ElementDoesNotExistException
import org.springframework.stereotype.Service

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

}