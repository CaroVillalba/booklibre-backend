package ar.edu.unsam.phm.service

import ar.edu.unsam.phm.domain.*
import ar.edu.unsam.phm.dto.FiltroPrestamosDTO
import ar.edu.unsam.phm.dto.PageDTO
import ar.edu.unsam.phm.dto.PrestamoDTO
import ar.edu.unsam.phm.dto.ReservaDTO
import ar.edu.unsam.phm.exception.BusinessException
import ar.edu.unsam.phm.exception.ElementDoesNotExistException
import ar.edu.unsam.phm.mapper.PrestamoMapper
import ar.edu.unsam.phm.mapper.ReservaMapper
import ar.edu.unsam.phm.repository.LibroRepository
import ar.edu.unsam.phm.repository.ReservaRepository
import ar.edu.unsam.phm.repository.UsuarioRepository
import jakarta.transaction.Transactional
import org.springframework.stereotype.Service
import java.time.LocalDate

@Service
class ReservaService(
    private val reservaRepository: ReservaRepository,
    private val usuarioRepository: UsuarioRepository,
    private val libroRepository: LibroRepository,
) {
    @Transactional
    fun crearReserva(dto: ReservaDTO) {
        val lector = usuarioRepository.findById(dto.idLector)
            .orElseThrow { ElementDoesNotExistException("Usuario no encontrado") }

        val libro = libroRepository.findById(dto.idLibro)
            .orElseThrow { ElementDoesNotExistException("Libro no encontrado") }

        if (libro.duenio?.id == lector.id) {
            throw BusinessException("No podés reservar un libro que es tuyo")
        }

        val noDisponible = reservaRepository.existsByLibroIdAndFechaDesdeLessThanEqualAndFechaHastaGreaterThanEqual(dto.idLibro, dto.fechaHasta, dto.fechaDesde)
        if( noDisponible ) { throw BusinessException("El libro no se encuentra disponible")}

        val reserva = lector.realizarReserva(libro, dto.fechaDesde, dto.fechaHasta)

        if(reserva.fechasPasadas()){
            throw BusinessException("No se pueden realizar reservas para fechas pasadas")
        }

        reservaRepository.save(reserva)
        usuarioRepository.save(lector)

    }

    fun obtenerTodas(): List<ReservaDTO> = reservaRepository.findAll().map { reserva -> ReservaMapper.toDTO(reserva) }

    fun buscar(value: String): List<ReservaDTO> = reservaRepository.findByLibroTituloContainingIgnoreCase(value).map { reserva -> ReservaMapper.toDTO(reserva) }

    /////////////////////////////////////////////////////////////////////////////////////////////////

    //separar los prestamos
    //manejar la paginación siempre en el back
    fun misPrestamos(
        usuarioId: Long,
        filtros: FiltroPrestamosDTO
    ): PageDTO<PrestamoDTO> {

        val usuario = usuarioRepository.findById(usuarioId)
            .orElseThrow{ElementDoesNotExistException("Usuario $usuarioId no encontrado")}

        val esPrestadoAMi = filtros.tipo.uppercase() == "PRESTADOS_A_MI"

        // Obtener reservas ordenadas del repositorio
        val reservasOrdenadas = reservaRepository.prestamosPaginadosYOrdenados(
            usuarioId = usuarioId,
            tipo = filtros.tipo,
            busqueda = filtros.busqueda,
            sortBy = filtros.sortBy,
            direction = filtros.direction
        )

        // Mapear a DTOs
        val prestamosDTO = reservasOrdenadas.map { reserva: Reserva ->
            PrestamoMapper.toDTO(reserva, usuario, esPrestadoAMi)
        }

        // Paginar
        return paginarPrestamos(prestamosDTO, filtros.page, filtros.size)
    }

    private fun paginarPrestamos(
        prestamos: List<PrestamoDTO>,
        page: Int,
        size: Int
    ): PageDTO<PrestamoDTO> {
        val totalElements = prestamos.size
        val totalPages = if (totalElements == 0) 0 else (totalElements + size - 1) / size
        val fromIndex = page * size

        val content = if (fromIndex >= totalElements) {
            emptyList()
        } else {
            val toIndex = minOf(fromIndex + size, totalElements)
            prestamos.subList(fromIndex, toIndex)
        }

        return PageDTO(
            content = content,
            page = page,
            size = size,
            totalElements = totalElements,
            totalPages = totalPages
        )
    }


    @Transactional
    fun agregarReseña(reservaId: Long, rating: Double, texto: String, autorId: Long) {
        val reserva = reservaRepository.findById(reservaId)
            .orElseThrow { ElementDoesNotExistException("Reserva $reservaId no encontrada") }

        val autor = usuarioRepository.findById(autorId)
            .orElseThrow { ElementDoesNotExistException("Usuario $autorId no encontrado") }

        if (reserva.lector.id != autorId)
            throw BusinessException("Solo el lector de la reserva puede dejar una reseña")

        reserva.agregarResenia(Resenia(
            rating = rating,
            texto = texto,
            fecha = LocalDate.now(),
            autor = autor
        ))

        reservaRepository.save(reserva)
    }

    /////////////////////////////////////////////////////////////////////////////////////////////////

    //TODO: Solucionado por ahora, ya que la función anterior está comentada en el repo. Después hay que revisar.

    fun libroEstaDisponible(libro: Libro, desde: LocalDate, hasta: LocalDate): Boolean {
        return !reservaRepository.existsByLibroIdAndFechaDesdeLessThanEqualAndFechaHastaGreaterThanEqual(
            libroId = libro.id!!,
            hasta = hasta,
            desde = desde
        )
    }
}