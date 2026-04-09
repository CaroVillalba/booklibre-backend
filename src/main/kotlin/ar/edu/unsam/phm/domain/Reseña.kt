package ar.edu.unsam.phm.domain

import java.time.LocalDate

class Reseña (
    val rating: Double,
    val texto: String,
    val fecha: LocalDate,
    val autor: Usuario
)