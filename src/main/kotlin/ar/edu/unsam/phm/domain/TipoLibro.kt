/*
package ar.edu.unsam.phm.domain

import kotlin.math.ceil

interface TipoLibro {
    fun calcularPlus(libro: Libro, usuario: Usuario): Int
}

object LibroComun : TipoLibro {
    override fun calcularPlus(libro: Libro, usuario: Usuario): Int {
        val factor = if (usuario.biblioKarmas < 1000) 5 else 2
        return libro.cantidadPaginas * factor
    }
}

object LibroConDedicatoria : TipoLibro {
    override fun calcularPlus(libro: Libro, usuario: Usuario): Int {
        return 200 + (10 * libro.reservas.size)
    }
}

object LibroColeccionable : TipoLibro {
    override fun calcularPlus(libro: Libro, usuario: Usuario): Int {
        val quintaParte = ceil(usuario.biblioKarmas / 5.0).toInt()
        return quintaParte + libro.cantidadPaginas
    }
}

//hacerlo con herencia -- template*/
