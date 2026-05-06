package ar.edu.unsam.phm.domain

import java.time.LocalDate

class Resenia (
    val autorId: Long,

    val rating: Double = 0.0,
    val texto: String = "",
    val fecha: LocalDate = LocalDate.now()
)
