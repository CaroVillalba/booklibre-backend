package ar.edu.unsam.phm.dto

import ar.edu.unsam.phm.domain.Libro
import java.time.LocalDate
import java.time.LocalDateTime

class ReservaDTO(
    val id: Int?,
    val tituloLibro: String,
    val nombreLector: String,
    val fechaDesde: LocalDate,
    val fechaHasta: LocalDate,
) {

}