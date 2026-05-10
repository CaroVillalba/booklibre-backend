package ar.edu.unsam.phm.dto

data class ReseniaDTO(
    val rating: Double,
    val texto: String,
    val fecha: String,       // ISO string
    val autorNombre: String
)

