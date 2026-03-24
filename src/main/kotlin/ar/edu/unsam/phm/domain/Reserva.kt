package ar.edu.unsam.phm.domain

import java.time.LocalDate
import java.time.temporal.ChronoUnit

class Reserva(
    val lector: Usuario,
    val libro: Libro,
    val fechaDesde: LocalDate,
    val fechaHasta: LocalDate,
    var reseña: Reseña? = null
): Entity() {
    init {
        require(!fechaHasta.isBefore(fechaDesde)){
            "La fecha de final de reserva no puede ser anterior a la fecha de inicio de reserva"
        }
    }

    fun diasDeReserva(): Int {
        return ChronoUnit.DAYS.between(fechaDesde, fechaHasta).toInt() + 1
    }

    fun calcularBibliokarmas(): Int {
        val puntosPorDias = diasDeReserva() * 5

        val plusDeLibro = libro.calcularPlus(lector)

        return puntosPorDias + plusDeLibro
    }

    fun seSuperpone(otra: Reserva): Boolean {
        return !(fechaHasta.isBefore(otra.fechaDesde) || fechaDesde.isAfter(otra.fechaHasta))
    }

    fun seSuperponeConRango(desde: LocalDate, hasta: LocalDate): Boolean {
        return !(fechaHasta.isBefore(desde) || fechaDesde.isAfter(hasta))
    }

    fun diasRestantes():Int{
        return ChronoUnit.DAYS.between(LocalDate.now(), fechaHasta).toInt()
    }

    fun estaProximaAVencer(): Boolean{
        val dias = diasRestantes()
        return dias in 0..2
    }

    fun estaActiva(): Boolean {
        val hoy = LocalDate.now()
        return !hoy.isBefore(fechaDesde) && !hoy.isAfter(fechaHasta)
    }

    fun estaVencida(): Boolean {
        return LocalDate.now().isAfter(fechaHasta)
    }

}