package ar.edu.unsam.phm.dto

import java.time.LocalDate

enum class EstadoPrestamo {
    ACTIVO,
    PROXIMO_A_VENCER,
    DEVUELTO
}

data class PrestamoDTO(
    val id: String?,
    val tituloLibro: String,
    val autorLibro: String,
    val imgUrlLibro: String,
    val ratingLibro: Double?, // null cuando el libro no tiene reseñas todavía
    val bibliokarma: Int,
    val otroUsuario: String,
    val fechaDesde: LocalDate,
    val fechaHasta: LocalDate,
    val estado: EstadoPrestamo,
    val calificacion: Double? = null, //TODO: Prestar atención al tema  de la calificación
)