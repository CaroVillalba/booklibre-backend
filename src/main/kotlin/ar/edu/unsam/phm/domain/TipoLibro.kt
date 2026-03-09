package ar.edu.unsam.phm.domain

import kotlin.math.ceil

interface TipoLibro {
    fun calcularPlus(libro: Libro, usuario: Usuario): Int
}

object LibroComun : TipoLibro {
    override fun calcularPlus(libro: Libro, usuario: Usuario): Int {
        val factor = if (usuario.bibliokarmas < 1000) 5 else 2
        return libro.cantidadPaginas * factor
    }
}

object LibroConDedicatoria : TipoLibro {
    override fun calcularPlus(libro: Libro, usuario: Usuario): Int {
        return 200 + (10 * libro.cantidadReservas)
    }
}

object LibroColeccionable : TipoLibro {
    override fun calcularPlus(libro: Libro, usuario: Usuario): Int {
        val quintaParte = ceil(usuario.bibliokarmas / 5.0).toInt()
        return quintaParte + libro.cantidadPaginas
    }
}