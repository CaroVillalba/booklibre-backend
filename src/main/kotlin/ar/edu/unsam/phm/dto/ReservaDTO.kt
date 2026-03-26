package ar.edu.unsam.phm.dto

import java.time.LocalDate

//TODO: Se cambia de class a data class. Ojo que esta decisión no repercuta en otros archivos.

data class ReservaDTO(
    val id: Int?,
    val idLibro: Int?,
    val idLector: Int?,
    val fechaDesde: LocalDate,
    val fechaHasta: LocalDate,
)