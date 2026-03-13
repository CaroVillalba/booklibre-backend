/*package ar.edu.unsam.phm.domain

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
    val reservas: MutableList<Reserva> = mutableListOf() //Dependencia circular , relacion bidireccional
) : Entity (){
    fun calcularBiblioKarmas(dias: Int, usuario: Usuario): Int {
        return (dias * 5)  + tipo.calcularPlus(this, usuario)
    }

    fun estaDisponible(desde: LocalDate, hasta: LocalDate): Boolean {
        return reservas.none { reserva ->
            reserva.seSuperponeConRango(desde, hasta)
        }
    }
}*/
package ar.edu.unsam.phm.domain

import java.time.LocalDate
import kotlin.math.ceil

abstract class Libro(
    var titulo: String,
    var descripcion: String,
    var genero: Genero,
    var autor: String,
    var cantidadPaginas: Int,
    var isbn13: String,
    var idioma: Idioma,
    var editorial: String,
    var fechaPublicacion: LocalDate,
    var estado: EstadoLibro,
    val reservas: MutableList<Reserva> = mutableListOf(),
    open val tipo: String = "ABSTRACT"
) : Entity() {

    // Template Method: el algoritmo general está acá
    fun calcularBiblioKarmas(dias: Int, usuario: Usuario): Int {
        return (dias * 5) + calcularPlus(usuario)
    }

    // Hook: cada subclase define su propio plus
    abstract fun calcularPlus(usuario: Usuario): Int

    fun estaDisponible(desde: LocalDate, hasta: LocalDate): Boolean {
        return reservas.none { reserva ->
            reserva.seSuperponeConRango(desde, hasta)
        }
    }
}

class LibroComun(
    titulo: String,
    descripcion: String,
    genero: Genero,
    autor: String,
    cantidadPaginas: Int,
    isbn13: String,
    idioma: Idioma,
    editorial: String,
    fechaPublicacion: java.time.LocalDate,
    estado: EstadoLibro,
    reservas: MutableList<Reserva> = mutableListOf(),
    override val tipo: String = "COMUN"
) : Libro(titulo, descripcion, genero, autor, cantidadPaginas, isbn13, idioma, editorial, fechaPublicacion, estado, reservas) {

    override fun calcularPlus(usuario: Usuario): Int {
        val factor = if (usuario.biblioKarmas < 1000) 5 else 2
        return cantidadPaginas * factor
    }
}

class LibroConDedicatoria(
    titulo: String,
    descripcion: String,
    genero: Genero,
    autor: String,
    cantidadPaginas: Int,
    isbn13: String,
    idioma: Idioma,
    editorial: String,
    fechaPublicacion: java.time.LocalDate,
    estado: EstadoLibro,
    reservas: MutableList<Reserva> = mutableListOf(),
    override val tipo: String = "DEDICATORIA"
) : Libro(titulo, descripcion, genero, autor, cantidadPaginas, isbn13, idioma, editorial, fechaPublicacion, estado, reservas) {

    override fun calcularPlus(usuario: Usuario): Int {
        return 200 + (10 * reservas.size)
    }
}

class LibroColeccionable(
    titulo: String,
    descripcion: String,
    genero: Genero,
    autor: String,
    cantidadPaginas: Int,
    isbn13: String,
    idioma: Idioma,
    editorial: String,
    fechaPublicacion: java.time.LocalDate,
    estado: EstadoLibro,
    reservas: MutableList<Reserva> = mutableListOf(),
    override val tipo: String = "COLECCIONABLE"
) : Libro(titulo, descripcion, genero, autor, cantidadPaginas, isbn13, idioma, editorial, fechaPublicacion, estado, reservas) {

    override fun calcularPlus(usuario: Usuario): Int {
        val quintaParte = ceil(usuario.biblioKarmas / 5.0).toInt()
        return quintaParte + cantidadPaginas
    }
}
