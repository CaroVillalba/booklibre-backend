package ar.edu.unsam.phm.dto

import org.bson.types.ObjectId
import java.time.LocalDate

data class LibroDTO(
    val id: ObjectId?,
    val imgUrl: String,
    val titulo: String,
    val tipo: String,
    val descripcion: String,
    val genero: String,
    val rating: Double?, // null cuando el libro no tiene reseñas todavía
    val autor: String,
    val cantidadPaginas: Int,
    val isbn13: String,
    val idioma: String,
    val editorial: String,
    val fechaPublicacion: LocalDate,
    val estado: String,
    val duenioId: Long?,
    val duenioNombre: String,
    var bibliokarma: Int
)