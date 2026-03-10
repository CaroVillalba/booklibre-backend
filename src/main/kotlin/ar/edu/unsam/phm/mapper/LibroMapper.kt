package ar.edu.unsam.phm.mapper

import ar.edu.unsam.phm.domain.EstadoLibro
import ar.edu.unsam.phm.domain.Genero
import ar.edu.unsam.phm.domain.Idioma
import ar.edu.unsam.phm.domain.Libro
import ar.edu.unsam.phm.domain.LibroColeccionable
import ar.edu.unsam.phm.domain.LibroComun
import ar.edu.unsam.phm.domain.LibroConDedicatoria
import ar.edu.unsam.phm.domain.TipoLibro
import ar.edu.unsam.phm.dto.LibroDTO
import ar.edu.unsam.phm.exception.TipoLibroDesconocidoException
import java.time.LocalDate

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
            else -> throw TipoLibroDesconocidoException("El tipo de libro $tipo no es reconocido por el sistema")
        }

    fun toEntity(dto: LibroDTO): Libro {
        return Libro(
            dto.titulo,
            tipoLibroDesdeDTO(dto.tipo),
            dto.descripcion,
            Genero.valueOf(dto.genero),
            dto.autor,
            dto.cantidadPaginas,
            dto.isbn13,
            Idioma.valueOf(dto.idioma),
            dto.editorial,
            LocalDate.parse(dto.fechaPublicacion),
            EstadoLibro.valueOf(dto.estado)
        )
    }

    private fun tipoLibroDesdeDTO(tipo: String): TipoLibro =
        when (tipo) {
            "COMUN" -> LibroComun
            "DEDICATORIA" -> LibroConDedicatoria
            "COLECCIONABLE" -> LibroColeccionable
            else -> throw TipoLibroDesconocidoException(tipo)
        }
}