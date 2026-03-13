package ar.edu.unsam.phm.mapper

import ar.edu.unsam.phm.domain.EstadoLibro
import ar.edu.unsam.phm.domain.Genero
import ar.edu.unsam.phm.domain.Idioma
import ar.edu.unsam.phm.domain.Libro
import ar.edu.unsam.phm.domain.LibroColeccionable
import ar.edu.unsam.phm.domain.LibroComun
import ar.edu.unsam.phm.domain.LibroConDedicatoria
import ar.edu.unsam.phm.dto.LibroDTO
import ar.edu.unsam.phm.exception.BusinessException
import ar.edu.unsam.phm.exception.TipoLibroDesconocidoException
import java.time.LocalDate

object LibroMapper {
    fun toDTO(libro: Libro): LibroDTO {
        return LibroDTO(
            libro.id,
            libro.titulo,
            libro.tipo,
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

    fun toEntity(dto: LibroDTO): Libro {
        validarDTO(dto)

        when (dto.tipo) {
            "COMUN" -> return LibroComun(
                dto.titulo,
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
            "DEDICATORIA" -> return LibroConDedicatoria(
                dto.titulo,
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
            "COLECCIONABLE" -> return LibroColeccionable(
                dto.titulo,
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

        throw BusinessException("No se reconoce el tipo de libro")
    }


    fun updateEntity(dto: LibroDTO, existente: Libro) : Libro {
        validarDTO(dto)

        existente.titulo = dto.titulo
        existente.descripcion = dto.descripcion
        existente.autor = dto.autor
        existente.cantidadPaginas = dto.cantidadPaginas
        existente.isbn13 = dto.isbn13
        existente.editorial = dto.editorial
        existente.fechaPublicacion = LocalDate.parse(dto.fechaPublicacion)
        existente.estado = EstadoLibro.valueOf(dto.estado)
        return existente
    }

    fun validarDTO(dto: LibroDTO) {
        if (dto.titulo.isBlank()) throw BusinessException("El título del libro no puede estar vacío")
        if (dto.descripcion.isBlank()) throw BusinessException("La descripción del libro no puede estar vacía")
        if (dto.autor.isBlank()) throw BusinessException("El autor del libro no puede estar vacío")
        if (dto.editorial.isBlank()) throw BusinessException("La editorial del libro no puede estar vacía")

        if (dto.cantidadPaginas <= 0) throw BusinessException("La cantidad de páginas debe ser mayor a cero")

        if (dto.isbn13.isBlank()) throw BusinessException("El ISBN13 no puede estar vacío")
        if (!dto.isbn13.matches(Regex("^\\d{13}$"))) throw BusinessException("El ISBN13 debe tener exactamente 13 dígitos numéricos")

        if (dto.tipo.isBlank()) throw BusinessException("El tipo de libro no puede estar vacío")
        if (dto.genero.isBlank()) throw BusinessException("El género del libro no puede estar vacío")
        if (dto.idioma.isBlank()) throw BusinessException("El idioma del libro no puede estar vacío")
        if (dto.estado.isBlank()) throw BusinessException("El estado del libro no puede estar vacío")

        if (dto.fechaPublicacion.isBlank()) throw BusinessException("La fecha de publicación no puede estar vacía")
    }
}