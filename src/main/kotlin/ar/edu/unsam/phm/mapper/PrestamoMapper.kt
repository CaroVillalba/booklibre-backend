package ar.edu.unsam.phm.mapper

import ar.edu.unsam.phm.domain.Reserva
import ar.edu.unsam.phm.dto.EstadoPrestamo
import ar.edu.unsam.phm.dto.PrestamoDTO

/*
object PrestamoMapper {
    fun toDTO(
        reserva: Reserva,
        esPrestadoAMi: Boolean
    ): PrestamoDTO {
        val bibliokarma = reserva.bibliokarmasCalculados
        val otroUsuario =
            if (esPrestadoAMi) reserva.libro.duenio?.nombre ?: "Dueño desconocido"
            else reserva.lector.nombre
        val estado = calcularEstado(reserva)
        return PrestamoDTO(
            id = reserva.id,
            tituloLibro = reserva.libro.titulo,
            autorLibro = reserva.libro.autor,
            imgUrlLibro = reserva.libro.imgUrl,
            ratingLibro = reserva.libro.ratingPromedio, // REFACTOR: Usar el rating persistido en lugar de pasarlo como parámetro
            bibliokarma = bibliokarma,
            otroUsuario = otroUsuario,
            fechaDesde = reserva.fechaDesde,
            fechaHasta = reserva.fechaHasta,
            estado = estado,
            calificacion = reserva.resenia?.rating,
        )
    }
    private fun calcularEstado(reserva: Reserva): EstadoPrestamo = when {
        reserva.estaVencida() -> EstadoPrestamo.DEVUELTO
        reserva.estaProximaAVencer() -> EstadoPrestamo.PROXIMO_A_VENCER
        else -> EstadoPrestamo.ACTIVO
    }
}
 */