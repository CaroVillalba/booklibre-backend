package ar.edu.unsam.phm.repository.projections

import ar.edu.unsam.phm.domain.Genero
import ar.edu.unsam.phm.domain.Idioma
import ar.edu.unsam.phm.domain.Libro
import org.bson.types.ObjectId
import java.time.LocalDate

data class LibroConClicks(
    val id: ObjectId,
    val imgUrl: String,
    val titulo: String,
    val descripcion: String,
    val genero: Genero,
    val autor: String,
    val cantidadPaginas: Int,
    val isbn13: String,
    val idioma: Idioma,
    val editorial: String,
    val fechaPublicacion: LocalDate,
    val estado: String,
    val duenioId: Long,
    val cantidadDeReservas: Int,
    val activo: Boolean,
    val fechaAgregado: LocalDate,
    val ratingPromedio: Double,
    val clickCount: Long
)

data class LibroClicksDecorator(
    val libro: Libro,
    val clickCount: Long
)

data class LibrosPaginadosClicks(
    val data: List<LibroClicksDecorator>,
    val metadata: List<TotalMetadata>
)

data class TotalMetadata(
    val total: Long
)