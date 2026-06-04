package ar.edu.unsam.phm.dto

data class ConversionLibroKPI (
    val libroId: String,
    val clicks: Long,
    val reservas: Long,
    val conversion: Double
)