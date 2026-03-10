package ar.edu.unsam.phm.domain

import java.time.LocalDate

class Libro(
    //id: Int?,
    var titulo: String,
    val tipo: TipoLibro,
    var descripcion: String,
    var genero: Genero,
    var autor: String,
    var cantidadPaginas: Int,
    var isbn13: String,
    var idioma: Idioma,
    var editorial: String,
    var fechaPublicacion: LocalDate,
    var estado: EstadoLibro,
    var cantidadReservas: Int = 0, //length?
    val reservas: MutableList<Reserva> = mutableListOf()
) : Entity (){
    fun calcularBiblioKarmas(dias: Int, usuario: Usuario): Int {
        return (dias * 5)  + tipo.calcularPlus(this, usuario)
    }

    fun estaDisponible(desde: LocalDate, hasta: LocalDate): Boolean {
        return reservas.none { reserva ->
            reserva.seSuperponeConRango(desde, hasta)
        }
    }


}
