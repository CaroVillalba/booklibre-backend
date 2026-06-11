package ar.edu.unsam.phm.dto

data class ConversionLibroKPI (
    val libroId: String,
    val clicks: Int,
    val reservas: Int,
    val conversion: Double
)