package ar.edu.unsam.phm.dto

import ar.edu.unsam.phm.domain.Libro
import java.time.LocalDate

data class LibroDTO(
    val id: Int?,
    val titulo: String,
    val tipo: String,
    val descripcion: String,
    val genero: String,
    val autor: String,
    val cantidadPaginas: Int,
    val isbn13: String,
    val idioma: String,
    val editorial: String,
    val fechaPublicacion: LocalDate,
    val estado: String,
    val cantidadReservas: Int,
    val biblioKarmasPlus: Int? = null
)

fun Libro.toDTO(): LibroDTO = LibroDTO(
    id = this.id,
    titulo = this.titulo,
    tipo = this.tipo.javaClass.simpleName,
    descripcion = this.descripcion,
    genero = this.genero.name,
    autor = this.autor,
    cantidadPaginas = this.cantidadPaginas,
    isbn13 = this.isbn13,
    idioma = this.idioma.name,
    editorial = this.editorial,
    fechaPublicacion = this.fechaPublicacion,
    estado = this.estado.name,
    cantidadReservas = this.cantidadReservas
)