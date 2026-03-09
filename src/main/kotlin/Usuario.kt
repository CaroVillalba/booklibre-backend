package org.example.ar.edu.unsam.phm

import java.time.LocalDate

class Usuario (
    val nombre : String,
    var descripcion : String,
    var email : String,
    var celular : Int,
    var ciudad : String,
    var tipoUsuario : TipoUsuario,
    var reservas : List<Reserva>,
    var biblioKarmas : Int,
)
{

    fun reservarLibro(libro : Libro, desde : LocalDate, hasta : LocalDate) {
        val reserva = Reserva(this, libro, desde, hasta)
        reservas.add(reserva)
        libro.calcularBiblioKarma()
    }

}

interface TipoUsuario{
    // "Por el momento no tiene comportamiento asociado."
}

class Lector : TipoUsuario {
    // "Por el momento no tiene comportamiento asociado."
}


class Publicador : TipoUsuario {
    // "Por el momento no tiene comportamiento asociado."
}

class LectorPublicador (
        val tipoCombinado : List<TipoUsuario>
    )
    : TipoUsuario {
    // "Por el momento no tiene comportamiento asociado."
}

