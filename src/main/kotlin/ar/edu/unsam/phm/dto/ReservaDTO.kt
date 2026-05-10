package ar.edu.unsam.phm.dto

import org.bson.types.ObjectId
import java.time.LocalDate

data class ReservaDTO(
    val id: String?,
    val idLibro: ObjectId,
    val idLector: Long,
    val fechaDesde: LocalDate,
    val fechaHasta: LocalDate,
)