package ar.edu.unsam.phm.mapper

import ar.edu.unsam.phm.domain.Libro
import ar.edu.unsam.phm.domain.LibroColeccionable
import ar.edu.unsam.phm.domain.LibroComun
import ar.edu.unsam.phm.domain.LibroConDedicatoria
import ar.edu.unsam.phm.dto.LibroDTO
import ar.edu.unsam.phm.exception.TipoLibroDesconocidoException

object LibroMapper {
    fun toDTO(libro: Libro): LibroDTO {
        return LibroDTO(
            libro.titulo,
            libro.toDTO(),
            libro.descripcion,
            libro.genero.name,
            libro.autor,
            libro.cantidadPaginas,
            libro.isbn13,
            libro.idioma.name,
            libro.editorial,
            libro.fechaPublicacion.toString(),
            libro.estado.name
        )
    }

    private fun Libro.toDTO(): String =
        when (tipo) {
            LibroComun -> "COMUN"
            LibroConDedicatoria -> "DEDICATORIA"
            LibroColeccionable -> "COLECCIONABLE"
            else -> throw TipoLibroDesconocidoException()
        }
}