package ar.edu.unsam.phm.service

import ar.edu.unsam.phm.domain.*
import ar.edu.unsam.phm.dto.FiltroPrestamosDTO
import ar.edu.unsam.phm.dto.PageDTO
import ar.edu.unsam.phm.dto.PrestamoDTO
import ar.edu.unsam.phm.dto.PromedioPorTipoDTO
import ar.edu.unsam.phm.dto.ReservaDTO
import ar.edu.unsam.phm.exception.BusinessException
import ar.edu.unsam.phm.exception.ElementDoesNotExistException
import ar.edu.unsam.phm.mapper.PageMapper
import ar.edu.unsam.phm.mapper.PrestamoMapper
import ar.edu.unsam.phm.repository.LibroRepository
import ar.edu.unsam.phm.repository.ReservaRepository
import ar.edu.unsam.phm.repository.UsuarioRepository
import jakarta.transaction.Transactional
import org.bson.types.ObjectId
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
        val lector = usuarioRepository.findById(dto.lectorId)
            .orElseThrow { ElementDoesNotExistException("Usuario ${dto.lectorId} no encontrado") }

        val libro = libroRepository.findByIdAndActivoTrue(dto.libroId)
            .orElseThrow { ElementDoesNotExistException("Libro ${dto.libroId} no encontrado") }

        if (libro.duenioId == lector.id) throw BusinessException("No podés reservar un libro que es tuyo")



        val noDisponible = reservaRepository.existsByLibroIdAndFechaDesdeLessThanEqualAndFechaHastaGreaterThanEqual(libro.id!!,dto.fechaHasta,dto.fechaDesde)

        if (noDisponible){
            sincronizarReservaFaltante(libro, dto.fechaDesde,dto.fechaHasta)
            throw BusinessException("El libro no se encuentra disponible")
        }

        val reserva = lector.realizarReserva(libro, dto.fechaDesde, dto.fechaHasta)

        if (reserva.fechasPasadas()) throw BusinessException("No se pueden realizar reservas para fechas pasadas")

        val reservaGuardada = reservaRepository.save(reserva)

        libro.agregarReservaEmbebida(
            ReservaEmbebida(
                fechaDesde = reservaGuardada.fechaDesde,
                fechaHasta = reservaGuardada.fechaHasta,
            )
        )
        libroRepository.save(libro)
    }

    @Transactional
    fun agregarResenia(reservaId: Long, rating: Double, texto: String, autorId: Long) {
        val reserva = reservaRepository.findById(reservaId)
            .orElseThrow { ElementDoesNotExistException("Reserva $reservaId no encontrada") }

        val libro = libroRepository.findById(reserva.libroId)
            .orElseThrow { ElementDoesNotExistException("Libro para reserva $reservaId no encontrado") }

        val autor = usuarioRepository.findById(autorId)
            .orElseThrow { ElementDoesNotExistException("Usuario $autorId no encontrado") }

        reserva.agregarResenia(
            Resenia(
                rating = rating,
                texto = texto,
                fecha = LocalDate.now(),
                autor = autor
            )
        )

        reservaRepository.save(reserva)

        recalcularRatingPromedio(libro.id!!)

        libro.agregarReseniaEmbebida(
            ReseniaEmbebida(
                autorId = autor.id!!,
                autorNombre = autor.nombre,
                rating = rating,
                texto = texto
            )
        )
        libroRepository.save(libro)
    }


    // fun buscar(value: String): List<ReservaDTO> = reservaRepository.findByLibroTituloContainingIgnoreCase(value).map { reserva -> ReservaMapper.toDTO(reserva) }

    /////////////////////////////////////////////////////////////////////////////////////////////////

    fun misPrestamos(
        usuarioId: Long,
        filtros: FiltroPrestamosDTO
    ): PageDTO<PrestamoDTO> {

        val pageable = PageRequest.of(filtros.page, filtros.size, Sort.by(filtros.sortBy).and(Sort.by(Sort.Direction.ASC, "id")))

        val esPrestadoAMi = filtros.tipo.uppercase() == "PRESTADOS_A_MI"

        val paginaReservas: Page<Reserva> = if (esPrestadoAMi) {
            reservaRepository.findPrestadosAMi(usuarioId, filtros.busqueda, pageable)
        } else {
            reservaRepository.findPrestadosPorMi(usuarioId, filtros.busqueda, pageable)
        }

        val prestamosDTO = paginaReservas.content.map { reserva ->
            PrestamoMapper.toDTO(
                reserva = reserva,
                esPrestadoAMi = esPrestadoAMi
            )
        }

        return PageMapper.toDTO(paginaReservas, prestamosDTO)
    }

    fun obtenerReseniasPaginadasPorId(id: ObjectId, pageNumber: Int, pageSize: Int): Page<Resenia> {
        val page = PageRequest.of(pageNumber, pageSize)
        val pageResenia = reservaRepository.findReseniaByLibroId(id, page)
        return pageResenia
    }

    private fun recalcularRatingPromedio(libroId: ObjectId) {
        val libro = libroRepository.findByIdAndActivoTrue(libroId)
            .orElseThrow { ElementDoesNotExistException("Libro $libroId no encontrado") }

        val ratings = reservaRepository
            .findByLibroId(libroId)
            .mapNotNull { it.resenia?.rating }

        libro.ratingPromedio =
            if (ratings.isEmpty()) null
            else ratings.average()

        libroRepository.save(libro)
    }

    private fun sincronizarReservaFaltante(libro: Libro, fechaDesde: LocalDate, fechaHasta: LocalDate) {
        val reserva = reservaRepository.findByLibroIdAndFechaDesdeLessThanEqualAndFechaHastaGreaterThanEqual(
            libro.id!!, fechaHasta, fechaDesde
        ).firstOrNull() ?: return

        libro.agregarReservaEmbebida(
            ReservaEmbebida(
                fechaDesde = reserva.fechaDesde,
                fechaHasta = reserva.fechaHasta,
            )
        )
        libroRepository.save(libro)
    }

    fun getAnalisisCalificaciones() : List<PromedioPorTipoDTO>{
        return reservaRepository.obtenerPromedioCalificacionPorTipo()
    }
}