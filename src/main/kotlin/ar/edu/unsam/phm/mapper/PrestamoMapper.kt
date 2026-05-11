package ar.edu.unsam.phm.mapper

import ar.edu.unsam.phm.domain.Libro
import ar.edu.unsam.phm.domain.Reserva
import ar.edu.unsam.phm.dto.EstadoPrestamo
import ar.edu.unsam.phm.dto.PrestamoDTO


object PrestamoMapper {
    fun toDTO(
        reserva: Reserva,
        libro: Libro,
        esPrestadoAMi: Boolean
    ): PrestamoDTO {
        val estado = calcularEstado(reserva)

        val otroUsuario = if (esPrestadoAMi) "Dueño de ${libro.titulo}" else reserva.lector.nombre

        return PrestamoDTO(
            id = reserva.id,
            tituloLibro = libro.titulo,
            autorLibro = libro.autor,
            imgUrlLibro = libro.imgUrl,
            ratingLibro = libro.ratingPromedio,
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