package ar.edu.unsam.phm.domain

import java.time.LocalDate

class Libro(
    //id: Int?,
    val titulo: String,
    val tipo: TipoLibro,
    val descripcion: String,
    val genero: Genero,
    val autor: String,
    val cantidadPaginas: Int,
    val isbn13: String,
    val idioma: Idioma,
    val editorial: String,
    val fechaPublicacion: LocalDate,
    val estado: EstadoLibro,
    var cantidadReservas: Int = 0, //length?
    val reservas: MutableList<Reserva> = mutableListOf(),
    id: Int
): Entity (id) {
    fun calcularBiblioKarmas(dias: Int, usuario: Usuario): Int {
        return (dias * 5)  + tipo.calcularPlus(this, usuario)
    }

    fun estaDisponible(desde: LocalDate, hasta: LocalDate): Boolean {
        return reservas.none { reserva ->
            reserva.seSuperponeConRango(desde, hasta)
        }
    }
}
