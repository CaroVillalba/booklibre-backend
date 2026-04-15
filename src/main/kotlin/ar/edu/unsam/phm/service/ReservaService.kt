package ar.edu.unsam.phm.service

import ar.edu.unsam.phm.domain.*
import ar.edu.unsam.phm.dto.FiltroPrestamosDTO
import ar.edu.unsam.phm.dto.PageDTO
import ar.edu.unsam.phm.dto.PrestamoDTO
import ar.edu.unsam.phm.dto.ReservaDTO
import ar.edu.unsam.phm.dto.ReseñaDTO
import ar.edu.unsam.phm.exception.BusinessException
import ar.edu.unsam.phm.exception.ElementDoesNotExistException
import ar.edu.unsam.phm.mapper.PrestamoMapper
import ar.edu.unsam.phm.mapper.ReservaMapper
import ar.edu.unsam.phm.repository.LibroRepository
import ar.edu.unsam.phm.repository.ReservaRepository
import ar.edu.unsam.phm.repository.UsuarioRepository
import jakarta.transaction.Transactional
import org.springframework.boot.autoconfigure.data.web.SpringDataWebProperties
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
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
    fun misPrestamos(
        usuarioId: Long,
        filtros: FiltroPrestamosDTO
    ): PageDTO<PrestamoDTO> {
        usuarioRepository.findById(usuarioId)
            .orElseThrow { ElementDoesNotExistException("Usuario $usuarioId no encontrado") }
        val pageable = PageRequest.of(filtros.page, filtros.size)
        val paginaReservas = when (filtros.tipo.uppercase()) {
            "PRESTADOS_A_MI" -> reservaRepository.findPrestadosAMi(usuarioId, filtros.busqueda, pageable)
            "PRESTADOS_POR_MI" -> reservaRepository.findPrestadosPorMi(usuarioId, filtros.busqueda, pageable)
            else -> Page.empty()
        }
        val esPrestadoAMi = filtros.tipo.uppercase() == "PRESTADOS_A_MI"
        val prestamosDTO = paginaReservas.content.map { reserva ->
            val libroId = reserva.libro.id
                ?: throw ElementDoesNotExistException("Libro sin id en reserva ${reserva.id}")
            val ratingPromedioLibro = libroRepository.findRatingPromedioByLibroId(libroId)
            PrestamoMapper.toDTO(
                reserva = reserva,
                esPrestadoAMi = esPrestadoAMi,
                ratingPromedioLibro = ratingPromedioLibro
            )
        }
        return PageDTO(
            content = prestamosDTO,
            page = paginaReservas.number,
            size = paginaReservas.size,
            totalElements = paginaReservas.totalElements.toInt(),
            totalPages = paginaReservas.totalPages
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

    fun obtenerReseñasPaginadasPorId(id: Long, pageNumber: Int, pageSize: Int): Page<Resenia> {
        val page = PageRequest.of(pageNumber, pageSize)
        val pageResenia = reservaRepository.findReseniaByLibroId(id, page)
        return pageResenia
    }

    /////////////////////////////////////////////////////////////////////////////////////////////////

//    //TODO: Solucionado por ahora, ya que la función anterior está comentada en el repo. Después hay que revisar.
//
//    fun libroEstaDisponible(libro: Libro, desde: LocalDate, hasta: LocalDate): Boolean {
//        return !reservaRepository.existsByLibroIdAndFechaDesdeLessThanEqualAndFechaHastaGreaterThanEqual(
//            libroId = libro.id!!,
//            hasta = hasta,
//            desde = desde
//        )
//    }
}