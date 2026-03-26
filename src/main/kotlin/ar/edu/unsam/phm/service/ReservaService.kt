package ar.edu.unsam.phm.service

import ar.edu.unsam.phm.domain.*
import ar.edu.unsam.phm.dto.PrestamoDTO
import ar.edu.unsam.phm.dto.ReservaDTO
import ar.edu.unsam.phm.exception.BusinessException
import ar.edu.unsam.phm.exception.ElementDoesNotExistException
import ar.edu.unsam.phm.mapper.PrestamoMapper
import ar.edu.unsam.phm.mapper.ReservaMapper
import org.springframework.stereotype.Service
import java.time.LocalDate

@Service
class ReservaService(
    private val reservaRepository: ReservaRepository,
    private val usuarioRepository: UsuarioRepository,
    private val libroRepository: LibroRepository,
) {

    fun crearReserva(dto: ReservaDTO) {
        val lector = usuarioRepository.getById(dto.idLector)
            ?: throw ElementDoesNotExistException("Usuario no encontrado")

        val libro = libroRepository.getById(dto.idLibro)
            ?: throw ElementDoesNotExistException("Libro no encontrado")

        if (libro.duenio?.id == lector.id) {
            throw BusinessException("No podés reservar un libro que es tuyo")
        }

        if (dto.fechaDesde >= dto.fechaHasta) {
            throw BusinessException("La fecha de recogida debe ser anterior a la fecha de la devolución")
        }

        if(dto.fechaDesde.isBefore(LocalDate.now())) {
            throw BusinessException("No se pueden realizar reservas para fechas pasadas")
        }

        if(!reservaRepository.libroEstaDisponible(libro, dto.fechaDesde, dto.fechaHasta)){
            throw BusinessException("El libro ya no se encuentra disponible")
        }

        val reserva = lector.realizarReserva(libro, dto.fechaDesde, dto.fechaHasta)

        reservaRepository.create(reserva)
        usuarioRepository.update(lector)

    }

    fun obtenerTodas(): List<ReservaDTO> = reservaRepository.getAll().map { reserva -> ReservaMapper.toDTO(reserva) }

    fun buscar(value: String): List<ReservaDTO> = reservaRepository.search(value).map { reserva -> ReservaMapper.toDTO(reserva) }

    fun reservasDelLibro(libro: Libro): List<ReservaDTO> =
        reservaRepository.reservasDelLibro(libro).map { reserva -> ReservaMapper.toDTO(reserva) }

    fun reservasDelUsuario(usuario: Usuario): List<ReservaDTO> =
        reservaRepository.reservasDelUsuario(usuario).map { reserva -> ReservaMapper.toDTO(reserva) }

    /**
     * Devuelve las dos listas de préstamos para la pantalla MisPrestamos.
     * El rating se obtiene directamente desde libro.ratingPromedio() — ya no
     * pasa por ReservaRepository, cuyo ratingPromedio fue eliminado al mover
     * esa responsabilidad al dominio de Libro.
     */
    fun misPrestamos(usuarioId: Int): Map<String, List<PrestamoDTO>> {
        val usuario = usuarioRepository.getById(usuarioId)
            ?: throw ElementDoesNotExistException("Usuario $usuarioId no encontrado")

        val prestadosAMi = reservaRepository.reservasDelUsuario(usuario).map { reserva ->
            PrestamoMapper.toDTO(reserva, usuario, esPrestadoAMi = true)
        }

        val prestadosPorMi = reservaRepository.reservasRecibidas(usuario).map { reserva ->
            PrestamoMapper.toDTO(reserva, usuario,  esPrestadoAMi = false)
        }

        return mapOf(
            "prestadosAMi" to prestadosAMi,
            "prestadosPorMi" to prestadosPorMi,
        )
    }

    fun libroEstaDisponible(libro: Libro, desde: LocalDate, hasta: LocalDate): Boolean =
        reservaRepository.libroEstaDisponible(libro, desde, hasta)

    /**
     * Agrega una reseña a una reserva existente.
     * Validaciones de negocio (reserva ya reseñada, reserva vencida) viven en Reserva.agregarReseña()
     * porque son reglas del dominio. La validación de pertenencia queda acá porque
     * requiere contexto de seguridad — no es responsabilidad del dominio.
     *
     * TODO: cuando auth esté listo, reemplazar autorId por el usuario de la sesión HTTP
     *       y eliminar la búsqueda manual de autor por id.
     * TODO: VER las validaciones
     */
    fun agregarReseña(reservaId: Int, rating: Double, texto: String, autorId: Int) {
        val reserva = reservaRepository.getById(reservaId)
            ?: throw ElementDoesNotExistException("Reserva $reservaId no encontrada")

        val autor = usuarioRepository.getById(autorId)
            ?: throw ElementDoesNotExistException("Usuario $autorId no encontrado")

        if (reserva.lector.id != autorId)
            throw BusinessException("Solo el lector de la reserva puede dejar una reseña")

        reserva.agregarReseña(Reseña(
            rating = rating,
            texto = texto,
            fecha = LocalDate.now(),
            autor = autor
        ))
    }
}