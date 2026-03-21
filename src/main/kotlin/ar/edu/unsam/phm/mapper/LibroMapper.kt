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

    fun toDTO(libro: Libro, rating: Double, lector: Usuario, desde: LocalDate, hasta: LocalDate): LibroDTO {
        val dias = ChronoUnit.DAYS.between(desde, hasta).toInt().coerceAtLeast(1)
        val plus = libro.calcularPlus(lector)
        val bibliokarmasEstimados = (dias * 5) + plus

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
            libro.duenio.nombre,
            bibliokarmasEstimados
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