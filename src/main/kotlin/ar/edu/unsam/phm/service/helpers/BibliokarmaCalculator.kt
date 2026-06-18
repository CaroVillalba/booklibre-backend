package ar.edu.unsam.phm.service.helpers

import ar.edu.unsam.phm.domain.*
import ar.edu.unsam.phm.dto.LibroDTO
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.ceil

object BibliokarmaCalculator {
    fun calcular(libro: Libro, lector: Usuario, desde: LocalDate, hasta: LocalDate): Int {
        val puntosDias = calcularPuntosPorDias(desde, hasta)
        val plus = libro.calcularPlus(lector)
        return puntosDias + plus
    }

    fun calcular(
        libro: LibroDTO,
        lector: Usuario,
        desde: LocalDate,
        hasta: LocalDate
    ): Int {
        val puntosDias = calcularPuntosPorDias(desde, hasta)
        val plus =
            when (libro.tipo) {
                "COMUN" ->
                    libro.cantidadPaginas *
                            if (lector.biblioKarmas < 1000) 5 else 2

                "DEDICATORIA" ->
                    200 + (10 * libro.cantidadDeReservas)

                "COLECCIONABLE" ->
                    ceil(lector.biblioKarmas / 5.0).toInt() +
                            libro.cantidadPaginas

                else -> 0
            }
        return puntosDias + plus
    }

    private fun calcularPuntosPorDias(desde: LocalDate, hasta: LocalDate): Int {
        val puntosDias = ChronoUnit.DAYS.between(desde, hasta).toInt() + 1
        return puntosDias * 5
    }
}