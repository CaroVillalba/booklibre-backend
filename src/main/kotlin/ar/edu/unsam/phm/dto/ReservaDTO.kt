package ar.edu.unsam.phm.dto

import java.time.LocalDate

data class ReservaDTO(
    val id: String?,
    val idLibro: String,
    val idLector: Long,
    val fechaDesde: LocalDate,
    val fechaHasta: LocalDate,
)