package ar.edu.unsam.phm.domain

import java.time.LocalDate
import kotlin.math.ceil

/////////////////////////////////ENUMS/////////////////////////////////

enum class EstadoLibro {
    EXCELENTE,
    MUY_BUENO,
    BUENO,
    REGULAR,
    MALO
}

enum class Genero {
    DRAMA,
    CIENCIA_FICCION,
    ROMANCE,
    AUTOAYUDA,
    DISENO,
    LITERATURA
}

enum class Idioma {
    FRANCES,
    ESPANOL,
    INGLES,
    PORTUGUES
}

/////////////////////////////////CLASE LIBRO/////////////////////////////////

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
    val fechaAgregado: LocalDate = LocalDate.now()
) : Entity() {

    fun calcularBiblioKarmas(dias: Int, usuario: Usuario): Int {
        return (dias * 5) + calcularPlus(usuario)
    }

    abstract fun calcularPlus(usuario: Usuario): Int
}

/////////////////////////////////TEMPLATE/////////////////////////////////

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
    duenio: Usuario,
    var cantidadReservas: Int = 0 //Esto es lo más importante de este refactor, y ojo que también podríamos hacer que esta responsabilidad esté en el repo pero ya es sobrediseñar (consultar con profe?)
) : Libro(imgUrl, titulo, descripcion, genero, autor, cantidadPaginas, isbn13, idioma, editorial, fechaPublicacion, estado, duenio) {

    override fun calcularPlus(usuario: Usuario): Int {
        return 200 + (10 * cantidadReservas)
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