package ar.edu.unsam.phm.service

import ar.edu.unsam.phm.domain.*
import ar.edu.unsam.phm.dto.ReservaDTO
import ar.edu.unsam.phm.exception.ElementDoesNotExistException
import ar.edu.unsam.phm.mapper.ReservaMapper
import ar.edu.unsam.phm.mapper.toDTO
import org.springframework.stereotype.Service
import java.time.LocalDate

@Service
class ReservaService(private val reservaRepository: ReservaRepository, private val usuarioRepository: UsuarioRepository, private val libroRepository: LibroRepository) {

    fun crearReserva(dto: ReservaDTO) {
        val lector = usuarioRepository.searchByNombre(dto.nombreLector)
            ?: throw ElementDoesNotExistException("Usuario ${dto.nombreLector} no encontrado")

        val libro = libroRepository.searchByTitulo(dto.tituloLibro)
            ?: throw ElementDoesNotExistException("No se encontró un libro con título: ${dto.tituloLibro}")

        val reserva = ReservaMapper.toEntity(dto, lector, libro)

        reservaRepository.create(reserva)
    }


    fun obtenerTodas(): List<ReservaDTO> {
        return reservaRepository.getAll().map { it.toDTO() }
    }

    fun buscar(value: String): List<ReservaDTO> {
        return reservaRepository.search(value).map { it.toDTO() }
    }

    fun reservasDelLibro(libro: Libro): List<ReservaDTO> {
        return reservaRepository.reservasDelLibro(libro).map { it.toDTO() }
    }

    fun reservasDelUsuario(usuario: Usuario): List<ReservaDTO> {
        return reservaRepository.reservasDelUsuario(usuario).map { it.toDTO() }
    }
}

