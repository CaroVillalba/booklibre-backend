package ar.edu.unsam.phm.repository.projections

import java.time.LocalDate

data class LibroUsuarioProjection (
    val id: String,
    val titulo: String,
    val imgUrl: String,
    val autor: String,
    val genero: String,
    val fechaAgregado: LocalDate,
    var clickCount: Long,
    val estaDisponible: Boolean
)