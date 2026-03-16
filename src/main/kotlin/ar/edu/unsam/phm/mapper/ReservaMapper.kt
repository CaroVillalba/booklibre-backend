package ar.edu.unsam.phm.mapper

import ar.edu.unsam.phm.domain.Libro
import ar.edu.unsam.phm.domain.Reserva
import ar.edu.unsam.phm.domain.Usuario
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

object ReservaMapper{
    fun toEntity(dto: ReservaDTO, lector: Usuario, libro: Libro ): Reserva {
        return Reserva(
            lector = lector,
            libro = libro,
            fechaDesde = dto.fechaDesde,
            fechaHasta = dto.fechaHasta,
        )
    }


}