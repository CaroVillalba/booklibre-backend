package ar.edu.unsam.phm.dto

import ar.edu.unsam.phm.domain.Libro
import java.time.LocalDate

data class LibroDTO(
    val id: Int?,
    val titulo: String,
    val tipo: String,
    val descripcion: String,
    val genero: String,
    val autor: String,
    val cantidadPaginas: Int,
    val isbn13: String,
    val idioma: String,
    val editorial: String,
    val fechaPublicacion: String,
    val estado: String,
)