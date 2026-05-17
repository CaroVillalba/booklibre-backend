package ar.edu.unsam.phm.dto

import ar.edu.unsam.phm.domain.Genero
import org.bson.types.ObjectId
import java.time.LocalDate

data class LibroUsuarioDTO(
    val id: ObjectId?,
    val titulo: String,
    val imgUrl: String,
    val autor: String,
    val genero: Genero, //TODO: Usa el tipo de dominio directamente, mientras que los otros DTO usan String. Hay que elegir una convencion.
    val disponible: Boolean,
    val fechaAgregado: LocalDate,
    var clicks: Long = 0
)
