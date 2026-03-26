package ar.edu.unsam.phm.mapper

import ar.edu.unsam.phm.domain.*
import ar.edu.unsam.phm.dto.LibroDTO
import ar.edu.unsam.phm.dto.LibroFormDTO
import ar.edu.unsam.phm.exception.TipoLibroDesconocidoException
import java.time.LocalDate
import java.time.temporal.ChronoUnit

object LibroMapper {

    fun toDTO(libro: Libro, lector: Usuario, desde: LocalDate, hasta: LocalDate): LibroDTO {
        val dias = ChronoUnit.DAYS.between(desde, hasta).toInt().coerceAtLeast(1)

        return LibroDTO(
            libro.id,
            libro.imgUrl,
            libro.titulo,
            libro.tipoToDTO(),
            libro.descripcion,
            libro.genero.name,
            libro.ratingPromedio(), // antes: libro.rating (campo mutable). Ahora se calcula dinámicamente desde las reseñas de las reservas del libro.
            libro.autor,
            libro.cantidadPaginas,
            libro.isbn13,
            libro.idioma.name,
            libro.editorial,
            libro.fechaPublicacion.toString(),
            libro.estado.name,
            libro.duenio?.id,
            libro.duenio?.nombre ?: "Sin dueño",
            bibliokarma = if (desde != null && hasta != null) {
                Reserva(lector, libro, desde, hasta).calcularBibliokarmas() //con dedicatoria se estan sumando mal (10 de mas)
            } else {
                libro.calcularPlus(lector)
            }
        )
    }

    fun toLibroAEditarDTO(libro: Libro): LibroFormDTO {
        return LibroFormDTO(
            libro.id,
            libro.imgUrl,
            libro.titulo,
            libro.tipoToDTO(),
            libro.genero.name,
            libro.autor,
            libro.idioma.name,
            libro.estado.name,
            libro.editorial,
            libro.fechaPublicacion.toString(),
            libro.cantidadPaginas,
            libro.isbn13,
            libro.descripcion
        )
    }

    private fun Libro.tipoToDTO(): String =
        when (this) {
            is LibroComun -> "COMUN"
            is LibroConDedicatoria -> "DEDICATORIA"
            is LibroColeccionable -> "COLECCIONABLE"
            else -> throw TipoLibroDesconocidoException("El tipo de libro ${this::class.simpleName} no es reconocido")
        }
}