package ar.edu.unsam.phm.mapper

import ar.edu.unsam.phm.domain.Libro
import ar.edu.unsam.phm.domain.Reserva
import ar.edu.unsam.phm.domain.Usuario
import ar.edu.unsam.phm.dto.ReservaDTO
import java.time.LocalDate

/*
object ReservaMapper{
    fun toDTO(reserva: Reserva): ReservaDTO {
        return ReservaDTO(
            id = reserva.id,
            idLibro = reserva.libro.id!!,
            idLector = reserva.lector.id!!,
            fechaDesde = reserva.fechaDesde,
            fechaHasta = reserva.fechaHasta,
        )
    }

    fun toEntity(dto: ReservaDTO, lector: Usuario, libro: Libro): Reserva {
        return Reserva(
            lector = lector,
            libro = libro,
            fechaDesde = dto.fechaDesde,
            fechaHasta = dto.fechaHasta,
        )
    }
}
 */