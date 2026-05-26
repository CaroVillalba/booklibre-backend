package ar.edu.unsam.phm.mapper

import ar.edu.unsam.phm.domain.Libro
import ar.edu.unsam.phm.domain.Reserva
import ar.edu.unsam.phm.domain.ReservaEmbebida
import ar.edu.unsam.phm.dto.EstadoPrestamo
import ar.edu.unsam.phm.dto.PrestamoDTO


object PrestamoMapper {
    fun toDTO(
        reserva: Reserva,
        esPrestadoAMi: Boolean
    ): PrestamoDTO {
        val estado = calcularEstado(reserva)

        val otroUsuario = if (esPrestadoAMi) reserva.duenioNombre ?: "Dueño anónimo" else reserva.lector.nombre

        return PrestamoDTO(
            id = reserva.id,
            tituloLibro = reserva.tituloLibro,
            autorLibro = reserva.autorLibro,
            imgUrlLibro = reserva.imgUrlLibro,
            bibliokarma = reserva.bibliokarmasCalculados,
            otroUsuario = otroUsuario,
            fechaDesde = reserva.fechaDesde,
            fechaHasta = reserva.fechaHasta,
            estado = estado,
            calificacion = reserva.resenia?.rating
        )
    }

    private fun calcularEstado(reserva: Reserva): EstadoPrestamo = when {
        reserva.estaVencida() -> EstadoPrestamo.DEVUELTO
        reserva.estaProximaAVencer() -> EstadoPrestamo.PROXIMO_A_VENCER
        else -> EstadoPrestamo.ACTIVO
    }

}
