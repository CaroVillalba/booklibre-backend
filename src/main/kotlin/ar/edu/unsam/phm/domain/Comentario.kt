package ar.edu.unsam.phm.domain

import java.time.LocalDate

class Comentario (
    //id: Int?,
    val puntaje: Int,
    val texto: String,
    val fecha: LocalDate,
    val autor: Usuario,
    val libro: Libro
) : Entity()