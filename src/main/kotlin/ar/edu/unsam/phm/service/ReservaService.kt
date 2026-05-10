package ar.edu.unsam.phm.service

import ar.edu.unsam.phm.domain.*
import ar.edu.unsam.phm.dto.ReservaDTO
import ar.edu.unsam.phm.exception.BusinessException
import ar.edu.unsam.phm.exception.ElementDoesNotExistException
//import ar.edu.unsam.phm.mapper.PrestamoMapper
//import ar.edu.unsam.phm.mapper.ReservaMapper
import ar.edu.unsam.phm.repository.ReservaRepository
import jakarta.transaction.Transactional
import org.bson.types.ObjectId
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.stereotype.Service
import java.time.LocalDate

@Service
class ReservaService(
    private val reservaRepository: ReservaRepository,
    private val usuarioService: UsuarioService,
    private val libroService: LibroService,
) {
    @Transactional
    fun crearReserva(dto: ReservaDTO) {
        val lector = usuarioService.getUsuarioPorId(dto.idLector)
        val libro = libroService.obtenerActivoPorId(dto.idLibro)

        if (libro.duenioId == lector.id) throw BusinessException("No podés reservar un libro que es tuyo")

        val reservas = reservaRepository.findByLibroId(libro.id!!)

        val noDisponible = reservas.any {
            it.seSuperponeConRango(dto.fechaDesde, dto.fechaHasta)
        }

        if (noDisponible) throw BusinessException("El libro no se encuentra disponible")

        val reserva = lector.realizarReserva(libro, dto.fechaDesde, dto.fechaHasta)

        if (reserva.fechasPasadas()) throw BusinessException("No se pueden realizar reservas para fechas pasadas")

        reservaRepository.save(reserva)

        libroService.actualizarLibro(libro)
    }

    @Transactional
    fun agregarResenia(reservaId: Long, rating: Double, texto: String, autorId: Long) {
        val libro = libroService.obtenerLibroPorReservaId(reservaId)

        val reserva = reservaRepository.findById(reservaId)
            .orElseThrow { ElementDoesNotExistException("Reserva $reservaId no encontrada") }

        val autor = usuarioService.getUsuarioPorId(autorId)

        //El id también sacar del jwt --- sale del header en controller
        if (reserva.lector.id != autorId)
            throw BusinessException("Solo el lector de la reserva puede dejar una reseña")

        reserva.agregarResenia(
            Resenia(
                rating = rating,
                texto = texto,
                fecha = LocalDate.now(),
                autor = autor
            )
        )

        recalcularRatingPromedio(libro.id!!)

        libroService.actualizarLibro(libro)
    }

    /*
    fun buscar(value: String): List<ReservaDTO> = reservaRepository.findByLibroTituloContainingIgnoreCase(value).map { reserva -> ReservaMapper.toDTO(reserva) }

    /////////////////////////////////////////////////////////////////////////////////////////////////
    fun misPrestamos(
        usuarioId: Long,
        filtros: FiltroPrestamosDTO
    ): PageDTO<PrestamoDTO> {
        usuarioRepository.findById(usuarioId) //extraerlo acá (jwt)
            .orElseThrow { ElementDoesNotExistException("Usuario $usuarioId no encontrado") }
        val pageable = PageRequest.of(filtros.page, filtros.size)
        val paginaReservas = when (filtros.tipo.uppercase()) {
            "PRESTADOS_A_MI" -> reservaRepository.findPrestadosAMi(usuarioId, filtros.busqueda, pageable)
            "PRESTADOS_POR_MI" -> reservaRepository.findPrestadosPorMi(usuarioId, filtros.busqueda, pageable)
            else -> Page.empty()
        }
        val esPrestadoAMi = filtros.tipo.uppercase() == "PRESTADOS_A_MI"


        val prestamosDTO = paginaReservas.content.map { reserva ->
            PrestamoMapper.toDTO(
                reserva = reserva,
                esPrestadoAMi = esPrestadoAMi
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
    */

    fun obtenerReseñasPaginadasPorId(id: ObjectId, pageNumber: Int, pageSize: Int): Page<Resenia> {
        val page = PageRequest.of(pageNumber, pageSize)
        val pageResenia = reservaRepository.findReseniaByLibroId(id, page)
        return pageResenia
    }


    private fun recalcularRatingPromedio(libroId: ObjectId) {
        val libro = libroService.obtenerActivoPorId(libroId)

        val ratings = reservaRepository
            .findByLibroId(libroId)
            .mapNotNull { it.resenia?.rating }

        libro.ratingPromedio =
            if (ratings.isEmpty()) null
            else ratings.average()

        libroService.actualizarLibro(libro)
    }
}