package ar.edu.unsam.phm.domain

import jakarta.persistence.Entity
import java.time.LocalDate

@Entity
class Reseña (
    val rating: Double,
    val texto: String,
    val fecha: LocalDate,
    val autor: Usuario
)