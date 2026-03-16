package ar.edu.unsam.phm.mapper

import ar.edu.unsam.phm.domain.EstadoLibro
import ar.edu.unsam.phm.domain.Genero
import ar.edu.unsam.phm.domain.Idioma
import ar.edu.unsam.phm.domain.Libro
import ar.edu.unsam.phm.domain.LibroColeccionable
import ar.edu.unsam.phm.domain.LibroComun
import ar.edu.unsam.phm.domain.LibroConDedicatoria
import ar.edu.unsam.phm.domain.Usuario
import ar.edu.unsam.phm.dto.LibroDTO
import ar.edu.unsam.phm.exception.BusinessException
import ar.edu.unsam.phm.exception.TipoLibroDesconocidoException
import java.time.LocalDate
import java.time.temporal.ChronoUnit

object LibroMapper {

    fun toDTO(libro: Libro, rating: Double): LibroDTO {
    fun toDTO(libro: Libro, lector: Usuario, desde: LocalDate, hasta: LocalDate): LibroDTO {
        val dias = ChronoUnit.DAYS.between(desde, hasta).toInt().coerceAtLeast(1)
        return LibroDTO(
            libro.id,
            libro.imgUrl,
            libro.titulo,
            libro.tipoToDTO(),
            libro.descripcion,
            libro.genero.name,
            rating,
            libro.autor,
            libro.cantidadPaginas,
            libro.isbn13,
            libro.idioma.name,
            libro.editorial,
            libro.fechaPublicacion.toString(),
            libro.estado.name,
            libro.duenio.id,
            libro.duenio.nombre
            libro.duenio.nombre,
            libro.calcularBiblioKarmas(dias, lector)
        )
    }

    private fun Libro.tipoToDTO(): String =
        when (this) {
            is LibroComun -> "COMUN"
            is LibroConDedicatoria -> "DEDICATORIA"
            is LibroColeccionable -> "COLECCIONABLE"
            else -> throw TipoLibroDesconocidoException("El tipo de libro ${this::class.simpleName} no es reconocido")
        }

    fun toEntity(dto: LibroDTO, duenio: Usuario): Libro {
        validarDTO(dto)

        val genero = Genero.valueOf(dto.genero)
        val idioma = Idioma.valueOf(dto.idioma)
        val fechaPublicacion = LocalDate.parse(dto.fechaPublicacion)
        val estado = EstadoLibro.valueOf(dto.estado)

        return when (dto.tipo) {
            "COMUN" -> LibroComun(
                dto.imgUrl, dto.titulo, dto.descripcion, genero, dto.autor, dto.cantidadPaginas,
                dto.isbn13, idioma, dto.editorial, fechaPublicacion, estado, duenio
            )
            "DEDICATORIA" -> LibroConDedicatoria(
                dto.imgUrl, dto.titulo, dto.descripcion, genero, dto.autor, dto.cantidadPaginas,
                dto.isbn13, idioma, dto.editorial, fechaPublicacion, estado, duenio
            )
            "COLECCIONABLE" -> LibroColeccionable(
                dto.imgUrl, dto.titulo, dto.descripcion, genero, dto.autor, dto.cantidadPaginas,
                dto.isbn13, idioma, dto.editorial, fechaPublicacion, estado, duenio
            )
            else -> throw TipoLibroDesconocidoException(dto.tipo)
        }
    }

    fun updateEntity(dto: LibroDTO, existente: Libro): Libro {
        validarDTO(dto)
        existente.imgUrl = dto.imgUrl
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
        if (dto.titulo.isBlank()) throw BusinessException("El título no puede estar vacío")
        if (dto.descripcion.isBlank()) throw BusinessException("La descripción no puede estar vacía")
        if (dto.autor.isBlank()) throw BusinessException("El autor no puede estar vacío")
        if (dto.editorial.isBlank()) throw BusinessException("La editorial no puede estar vacía")
        if (dto.cantidadPaginas <= 0) throw BusinessException("La cantidad de páginas debe ser mayor a cero")
        if (dto.isbn13.isBlank()) throw BusinessException("El ISBN13 no puede estar vacío")
        if (!dto.isbn13.matches(Regex("^\\d{13}$"))) throw BusinessException("El ISBN13 debe tener exactamente 13 dígitos numéricos")
        if (dto.tipo.isBlank()) throw BusinessException("El tipo no puede estar vacío")
        if (dto.genero.isBlank()) throw BusinessException("El género no puede estar vacío")
        if (dto.idioma.isBlank()) throw BusinessException("El idioma no puede estar vacío")
        if (dto.estado.isBlank()) throw BusinessException("El estado no puede estar vacío")
        if (dto.fechaPublicacion.isBlank()) throw BusinessException("La fecha de publicación no puede estar vacía")
    }
}