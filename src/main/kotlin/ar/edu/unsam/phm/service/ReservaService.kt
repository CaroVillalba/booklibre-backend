package ar.edu.unsam.phm.service

import ar.edu.unsam.phm.domain.Libro
import ar.edu.unsam.phm.domain.Reserva
import ar.edu.unsam.phm.domain.ReservaRepository
import ar.edu.unsam.phm.domain.Usuario
import ar.edu.unsam.phm.dto.ReservaDTO
import ar.edu.unsam.phm.mapper.toDTO
import org.springframework.stereotype.Service
import java.time.LocalDate

@Service
class ReservaService(private val reservaRepository: ReservaRepository)  {

    fun crearReserva(lector: Usuario, libro: Libro, desde: LocalDate, hasta:LocalDate): ReservaDTO {
        if(reservaRepository.existeReservaSuperpuesta(libro,desde,hasta)){
            throw RuntimeException("El libro ya está reservado en este rango de fechas.")
        }
        val reserva = Reserva(lector,libro,desde,hasta)
        reservaRepository.create(reserva)

        return reserva.toDTO()
    }

    fun obtenerTodas(): List<ReservaDTO>{
        return reservaRepository.getAll().map { it.toDTO() }
    }

    fun buscar(value:String):List<ReservaDTO>{
        return reservaRepository.search(value).map { it.toDTO() }
    }

    fun reservasDelLibro(libro:Libro):List<ReservaDTO>{
        return reservaRepository.reservasDelLibro(libro).map { it.toDTO() }
    }

    fun reservasDelUsuario(usuario: Usuario):List<ReservaDTO>{
        return reservaRepository.reservasDelUsuario(usuario).map { it.toDTO() }
    }

}