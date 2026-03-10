package ar.edu.unsam.phm.mapper

import ar.edu.unsam.phm.domain.Reserva
import ar.edu.unsam.phm.dto.ReservaDTO

fun Reserva.toDTO(): ReservaDTO {
    return ReservaDTO(
        id = id,
        tituloLibro = libro.titulo,
        nombreLector = lector.nombre,
        fechaDesde = fechaDesde,
        fechaHasta = fechaHasta,
    )
}