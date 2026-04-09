package ar.edu.unsam.phm.dto

import java.time.LocalDate

//TODO: Se cambia de class a data class. Ojo que esta decisión no repercuta en otros archivos.

data class ReservaDTO(
    val id: Long?,
    val idLibro: Long?,
    val idLector: Long?,
    val fechaDesde: LocalDate,
    val fechaHasta: LocalDate,
)