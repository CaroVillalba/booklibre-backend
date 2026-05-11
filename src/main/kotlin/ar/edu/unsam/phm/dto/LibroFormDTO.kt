package ar.edu.unsam.phm.dto

import org.bson.types.ObjectId
import java.time.LocalDate

data class LibroFormDTO (
    val id: ObjectId?,
    val imgUrl: String?,
    val titulo: String,
    val tipo: String,
    val genero: String,
    val autor: String,
    val idioma: String,
    val estado: String,
    val editorial: String,
    val fechaPublicacion: LocalDate,
    val cantidadPaginas: Int?,
    val isbn13: String,
    val descripcion: String
)