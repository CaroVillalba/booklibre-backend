package ar.edu.unsam.phm.dto

import org.bson.types.ObjectId
import java.time.LocalDate

data class ReservaDTO(
    val id: Long?,
    val libroId: ObjectId,
    val lectorId: Long,
    val fechaDesde: LocalDate,
    val fechaHasta: LocalDate,
)