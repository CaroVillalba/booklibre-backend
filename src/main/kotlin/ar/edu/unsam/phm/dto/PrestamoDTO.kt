package ar.edu.unsam.phm.dto

import java.time.LocalDate

enum class EstadoPrestamo {
    ACTIVO,
    PROXIMO_A_VENCER,
    DEVUELTO
}

data class PrestamoDTO(
    val id: Int?,
    // — Libro —
    val tituloLibro: String,
    val autorLibro: String,
    val imgUrlLibro: String,
    val ratingLibro: Double,
    val bibliokarma: Int,
    // — Otro usuario (quien prestó o quien recibió) —
    val otroUsuario: String,
    // — Fechas —
    val fechaDesde: LocalDate,
    val fechaHasta: LocalDate,
    // — Estado calculado en el back —
    val estado: EstadoPrestamo,
    // — Calificación existente (si ya fue calificado) —
    val calificacion: Double? = null,
)