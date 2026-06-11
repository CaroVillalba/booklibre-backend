package ar.edu.unsam.phm.dto

import java.time.LocalDate
import java.time.LocalDateTime

data class LibroUsuarioDTO(
    val id: String?,
    val titulo: String,
    val imgUrl: String,
    val autor: String,
    val genero: String,
    val disponible: Boolean,
    val fechaAgregado: LocalDateTime,
    var clicks: Long = 0
)
