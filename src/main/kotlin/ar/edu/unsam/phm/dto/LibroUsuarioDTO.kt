package ar.edu.unsam.phm.dto

import java.time.LocalDate

data class LibroUsuarioDTO(
    val id: String?,
    val titulo: String,
    val imgUrl: String,
    val autor: String,
    val genero: String,
    val disponible: Boolean,
    val fechaAgregado: LocalDate,
    var clicks: Long = 0
)
