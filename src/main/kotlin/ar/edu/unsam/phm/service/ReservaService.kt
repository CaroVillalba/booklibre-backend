package ar.edu.unsam.phm.service

import ar.edu.unsam.phm.domain.*
import ar.edu.unsam.phm.dto.PrestamoDTO
import ar.edu.unsam.phm.dto.ReservaDTO
import ar.edu.unsam.phm.exception.BusinessException
import ar.edu.unsam.phm.exception.ElementDoesNotExistException
import ar.edu.unsam.phm.mapper.PrestamoMapper
import ar.edu.unsam.phm.mapper.ReservaMapper
import ar.edu.unsam.phm.mapper.toDTO
import org.springframework.stereotype.Service
import java.time.LocalDate

@Service
class ReservaService(
    private val reservaRepository: ReservaRepository,
    private val usuarioRepository: UsuarioRepository,
    private val libroRepository: LibroRepository,
) {

    fun crearReserva(dto: ReservaDTO) {
        val lector = usuarioRepository.searchByNombre(dto.nombreLector)
            ?: throw ElementDoesNotExistException("Usuario ${dto.nombreLector} no encontrado")

        val libro = libroRepository.searchByTitulo(dto.tituloLibro)
            ?: throw ElementDoesNotExistException("No se encontró un libro con título: ${dto.tituloLibro}")

        if(dto.fechaDesde >= dto.fechaHasta) {
            throw BusinessException("La fecha de recogida debe ser anterior a la fecha de la devolución")
        }

        if(!reservaRepository.libroEstaDisponible(libro, dto.fechaDesde, dto.fechaHasta)){
            throw BusinessException("El libro ya no se encuentra disponible")
        }

        val reserva = ReservaMapper.toEntity(dto, lector, libro)
        libro.agregarReserva(reserva)
        reservaRepository.create(reserva)
    }

    fun obtenerTodas(): List<ReservaDTO> = reservaRepository.getAll().map { it.toDTO() }

    fun buscar(value: String): List<ReservaDTO> = reservaRepository.search(value).map { it.toDTO() }

    fun reservasDelLibro(libro: Libro): List<ReservaDTO> =
        reservaRepository.reservasDelLibro(libro).map { it.toDTO() }

    fun reservasDelUsuario(usuario: Usuario): List<ReservaDTO> =
        reservaRepository.reservasDelUsuario(usuario).map { it.toDTO() }

    /**
     * Devuelve las dos listas de préstamos para la pantalla MisPrestamos.
     * Cada Reserva se enriquece con rating y bibliokarma antes de mapear.
     */
    fun misPrestamos(usuarioId: Int): Map<String, List<PrestamoDTO>> {
        val usuario = usuarioRepository.getById(usuarioId)
            ?: throw ElementDoesNotExistException("Usuario $usuarioId no encontrado")

        val prestadosAMi = reservaRepository.reservasDelUsuario(usuario).map { reserva ->
            val rating = reservaRepository.ratingPromedio(reserva.libro)
            PrestamoMapper.toDTO(reserva, usuario, rating, esPrestadoAMi = true)
        }

        val prestadosPorMi = reservaRepository.reservasRecibidas(usuario).map { reserva ->
            val rating = reservaRepository.ratingPromedio(reserva.libro)
            PrestamoMapper.toDTO(reserva, usuario, rating, esPrestadoAMi = false)
        }

        return mapOf(
            "prestadosAMi" to prestadosAMi,
            "prestadosPorMi" to prestadosPorMi,
        )
    }

    fun ratingPromedio(libro: Libro): Double = reservaRepository.ratingPromedio(libro)

    fun libroEstaDisponible(libro: Libro, desde: LocalDate, hasta: LocalDate): Boolean =
        reservaRepository.libroEstaDisponible(libro, desde, hasta)


}