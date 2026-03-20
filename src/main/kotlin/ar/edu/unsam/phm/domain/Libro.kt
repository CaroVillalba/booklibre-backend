package ar.edu.unsam.phm.domain

import java.time.LocalDate
import kotlin.math.ceil

abstract class Libro(
    var imgUrl: String,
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
    val duenio: Usuario,
    val reservas: MutableList<Reserva> = mutableListOf(),
    val fechaAgregado: LocalDate = LocalDate.now()
) : Entity() {

    fun realizarReserva(lector: Usuario, desde: LocalDate, hasta: LocalDate) {
        val nuevaReserva = Reserva(lector, desde, hasta)

        val plus = calcularPlus(lector)

        val puntosTotales = nuevaReserva.calcularBibliokarmas(plus)

        lector.sumarBibliokarmas(puntosTotales)
        reservas.add(nuevaReserva)
    }

    abstract fun calcularPlus(usuario: Usuario): Int
}

class LibroComun(
    imgUrl: String,
    titulo: String,
    descripcion: String,
    genero: Genero,
    autor: String,
    cantidadPaginas: Int,
    isbn13: String,
    idioma: Idioma,
    editorial: String,
    fechaPublicacion: LocalDate,
    estado: EstadoLibro,
    duenio: Usuario
) : Libro(imgUrl, titulo, descripcion, genero, autor, cantidadPaginas, isbn13, idioma, editorial, fechaPublicacion, estado, duenio) {

    override fun calcularPlus(usuario: Usuario): Int {
        val factor = if (usuario.biblioKarmas < 1000) 5 else 2
        return cantidadPaginas * factor
    }
}

class LibroConDedicatoria(
    imgUrl: String,
    titulo: String,
    descripcion: String,
    genero: Genero,
    autor: String,
    cantidadPaginas: Int,
    isbn13: String,
    idioma: Idioma,
    editorial: String,
    fechaPublicacion: LocalDate,
    estado: EstadoLibro,
    duenio: Usuario
) : Libro(imgUrl, titulo, descripcion, genero, autor, cantidadPaginas, isbn13, idioma, editorial, fechaPublicacion, estado, duenio) {

    override fun calcularPlus(usuario: Usuario): Int {
        return 200 + (10 * reservas.size)
    }
}

class LibroColeccionable(
    imgUrl: String,
    titulo: String,
    descripcion: String,
    genero: Genero,
    autor: String,
    cantidadPaginas: Int,
    isbn13: String,
    idioma: Idioma,
    editorial: String,
    fechaPublicacion: LocalDate,
    estado: EstadoLibro,
    duenio: Usuario
) : Libro(imgUrl, titulo, descripcion, genero, autor, cantidadPaginas, isbn13, idioma, editorial, fechaPublicacion, estado, duenio) {

    override fun calcularPlus(usuario: Usuario): Int {
        val quintaParte = ceil(usuario.biblioKarmas / 5.0).toInt()
        return quintaParte + cantidadPaginas
    }
}