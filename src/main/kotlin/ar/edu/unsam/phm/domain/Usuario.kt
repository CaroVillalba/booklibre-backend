package ar.edu.unsam.phm.domain

import java.time.LocalDate

class Usuario (
    val nombre : String,
    var descripcion : String,
    var email : String,
    var celular : Int,
    var ciudad : String,
    var tipoUsuario : TipoUsuario,
    var reservas : MutableList<Reserva>,
    var biblioKarmas : Int,
) : Entity()
{
    fun reservarLibro(libro : Libro, desde : LocalDate, hasta : LocalDate): Reserva {
        require(libro.estaDisponible(desde, hasta)) {
            "El libro no está disponible en ese rango de fechas"
        }

        val reserva = Reserva(this, libro, desde, hasta)

        reservas.add(reserva)
        libro.reservas.add(reserva)
        val karmas = libro.calcularBiblioKarmas(reserva.diasDeReserva(), this)
        biblioKarmas += karmas

        return reserva
    }

}

//implementar ENUM acá:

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

