package ar.edu.unsam.phm.dto

data class ReseñaDTO(
    val rating: Double,
    val texto: String,
    val fecha: String,       // ISO string
    val autorNombre: String
)