package ar.edu.unsam.phm.domain;

import kotlin.math.ceil

interface TipoLibro {
    fun calcularPlus(libro: Libro, usuario: Usuario): Int
}

class LibroComun : TipoLibro {
    override fun calcularPlus(libro: Libro, usuario: Usuario): Int {
        val factor = if (usuario.bibliokarmas < 1000) 5 else 2
        return libro.cantidadPaginas * factor
    }
}

class LibroConDedicatoria : TipoLibro {
    override fun calcularPlus(libro: Libro, usuario: Usuario): Int {
        return 200 + (10 * libro.cantidadReservas)
    }
}

class LibroColeccionable : TipoLibro {
    override fun calcularPlus(libro: Libro, usuario: Usuario): Int {
        val quintaParte = ceil(usuario.bibliokarmas / 5.0).toInt()
        return quintaParte + libro.cantidadPaginas
    }
}