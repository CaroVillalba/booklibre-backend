package ar.edu.unsam.phm.dto

import ar.edu.unsam.phm.domain.Resenia

data class ReseñaDTO(
    val rating: Double,
    val texto: String,
    val fecha: String,       // ISO string
    val autorNombre: String
)

