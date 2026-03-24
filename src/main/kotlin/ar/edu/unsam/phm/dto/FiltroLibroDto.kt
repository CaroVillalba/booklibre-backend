package ar.edu.unsam.phm.dto

import java.time.LocalDate

data class FiltroLibroDTO(
    val titulo: String? = null,
    val generos: List<String>? = null,
    val paginasMin: Int? = null,
    val paginasMax: Int? = null,
    val isbn: String? = null,
    val desde: LocalDate,
    val hasta: LocalDate,
    val prestadoPorUsuario: String? = null,
    val page: Int = 0,
    val size: Int = 6,
    val sortBy: String = "titulo", // titulo, autor, duenioNombre, rating
    val direction: String = "asc" // asc o desc
)