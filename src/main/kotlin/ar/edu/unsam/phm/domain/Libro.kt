package ar.edu.unsam.phm.domain

import java.time.LocalDate

class Libro(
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
    var cantidadReservas: Int = 0
) {
    fun calcularBiblioKarmas(dias: Int, usuario: Usuario): Int {
        return (dias * 5)  + tipo.calcularPlus(this, usuario)
    }
}
//Los tipos de libros determinan cuántos BiblioKarmas le suman al lector. Los bibliokarmas son la unidad de scoring que pondera el nivel de lectura de un usuario. En todos los casos suma 5 bibliokarmas por cada día de reserva + un plus que depende del tipo.
//
//
//Para los libros comunes se calcula como la cantidad de páginas del libro multiplicado por 5 si es que el usuario tiene menos de 1000 bibliokarmas, o multiplicado por 2 de lo contrario.
//Para los libros con dedicatoria se calcula como 200 + 10 * cantidad de reservas que tiene el libro
//Para los libros coleccionables se calcula como la quinta parte de los bibliokarmas que tiene el usuario (no se trabaja con decimales, se redondea hacia el valor superior entero inmediato) + la cantidad de páginas del libro.
//
//
//
//Los tipos de libro no cambian con el tiempo.
//
//También vamos a poder reservar libros. En todos los casos tienen un rango de fechas en las cuales voy a usar el libro (desde y hasta). Solamente fecha y no hora. Al momento de reservar el libro se incrementan automáticamente los bibliokarmas al usuario lector.

