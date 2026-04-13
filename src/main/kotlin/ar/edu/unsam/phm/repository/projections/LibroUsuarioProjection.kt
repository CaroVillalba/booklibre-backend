package ar.edu.unsam.phm.repository.projections

import ar.edu.unsam.phm.domain.Genero
import java.time.LocalDate

interface LibroUsuarioProjection {
    val id: Long?
    val titulo: String
    val imgUrl: String
    val autor: String
    val genero: Genero
    val disponible: Boolean
    val fechaAgregado: LocalDate
}