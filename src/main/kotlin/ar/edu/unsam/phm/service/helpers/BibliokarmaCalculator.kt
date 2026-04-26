package ar.edu.unsam.phm.service.helpers

import ar.edu.unsam.phm.domain.*
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.ceil

object BibliokarmaCalculator {

    fun calcular(
        libro: Libro,
        lector: Usuario,
        reservasTotales: Int,
        desde: LocalDate,
        hasta: LocalDate
    ): Int {

        val puntosPorDias = calcularPuntosPorDias(desde, hasta)
        val plus = calcularPlus(libro, lector, reservasTotales)

        return puntosPorDias + plus
    }

    private fun calcularPuntosPorDias(desde: LocalDate, hasta: LocalDate): Int {
        val dias = ChronoUnit.DAYS.between(desde, hasta).toInt() + 1
        return dias * 5
    }

    private fun calcularPlus(
        libro: Libro,
        lector: Usuario,
        reservasTotales: Int
    ): Int {
        return when (libro) {

            is LibroComun -> {
                val factor = if (lector.biblioKarmas < 1000) 5 else 2
                libro.cantidadPaginas * factor
            }

            is LibroConDedicatoria -> {
                200 + (10 * reservasTotales)
            }

            is LibroColeccionable -> {
                val quintaParte = ceil(lector.biblioKarmas / 5.0).toInt()
                quintaParte + libro.cantidadPaginas
            }

            else -> 0
        }
    }
}