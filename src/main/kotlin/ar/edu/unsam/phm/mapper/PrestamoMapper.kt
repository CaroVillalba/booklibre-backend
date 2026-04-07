package ar.edu.unsam.phm.mapper

import ar.edu.unsam.phm.domain.Reserva
import ar.edu.unsam.phm.domain.Usuario
import ar.edu.unsam.phm.dto.EstadoPrestamo
import ar.edu.unsam.phm.dto.PrestamoDTO

object PrestamoMapper {

    /**
     * Convierte una Reserva en PrestamoDTO.
     *
     * @param reserva       La reserva a mapear.
     * @param usuarioActual El usuario que está mirando la pantalla,
     *                      necesario para calcular bibliokarma y determinar
     *                      quién es "el otro usuario".
     * @param esPrestadoAMi true  → el usuarioActual es el lector   (prestado A mí)
     *                      false → el usuarioActual es el dueño     (prestado POR mí)
     */
    fun toDTO(
        reserva: Reserva,
        usuarioActual: Usuario,
        esPrestadoAMi: Boolean,
    ): PrestamoDTO {
        val bibliokarma = reserva.bibliokarmasCalculados

        val otroUsuario = if (esPrestadoAMi) reserva.libro.duenio?.nombre ?: "Dueño desconocido" else reserva.lector.nombre

        val estado = calcularEstado(reserva)

        return PrestamoDTO(
            id = reserva.id,
            tituloLibro = reserva.libro.titulo,
            autorLibro = reserva.libro.autor,
            imgUrlLibro = reserva.libro.imgUrl,
            ratingLibro = reserva.libro.ratingPromedio(),  // promedio global del libro
            bibliokarma = bibliokarma,
            otroUsuario = otroUsuario,
            fechaDesde = reserva.fechaDesde,
            fechaHasta = reserva.fechaHasta,
            estado = estado,
            calificacion = reserva.resenia?.rating,         // reseña propia del usuario en esta reserva
        )
    }

    private fun calcularEstado(reserva: Reserva): EstadoPrestamo = when {
        reserva.estaVencida()        -> EstadoPrestamo.DEVUELTO
        reserva.estaProximaAVencer() -> EstadoPrestamo.PROXIMO_A_VENCER
        else                         -> EstadoPrestamo.ACTIVO
    }
}