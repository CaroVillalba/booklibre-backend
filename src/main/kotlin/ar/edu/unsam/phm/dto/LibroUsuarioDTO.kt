package ar.edu.unsam.phm.dto

import ar.edu.unsam.phm.domain.Genero
import java.time.LocalDate

data class LibroUsuarioDTO(
    val id: Int?,
    val titulo: String,
    val imgUrl: String,
    val autor: String,
    val genero: Genero,
    val disponible: Boolean,
    val fechaAgregado: LocalDate,
    )
