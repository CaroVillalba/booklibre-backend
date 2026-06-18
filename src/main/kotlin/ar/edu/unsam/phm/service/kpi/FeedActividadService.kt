package ar.edu.unsam.phm.service.kpi

import ar.edu.unsam.phm.dto.kpi.FeedActividadReciente
import ar.edu.unsam.phm.dto.kpi.FeedLibroAgregado
import ar.edu.unsam.phm.dto.kpi.FeedReservaConfirmada
import ar.edu.unsam.phm.repository.LibroRepository
import ar.edu.unsam.phm.repository.ReservaRepository
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.stereotype.Service

@Service
class FeedActividadService {
    @Autowired
    private lateinit var libroRepository: LibroRepository

    @Autowired
    private lateinit var reservaRepository: ReservaRepository

    fun getReservas(): List<FeedReservaConfirmada> {
        val reservasPageRequest = PageRequest.of(
            0,
            5,
            Sort.by(Sort.Direction.DESC, "fechaAgregado")
        )
        val reservas = reservaRepository.findAll(reservasPageRequest)

        return reservas.map {
                reserva ->
            FeedReservaConfirmada(
                "reservaConfirmada",
                reserva.fechaAgregado.toString(),
                reserva.lector.nombre,
                reserva.fechaDesde.toString(),
                reserva.fechaHasta.toString()
            )
        }.toList()
    }

    fun getLibros(): List<FeedLibroAgregado> {
        val librosPageRequest = PageRequest.of(
            0,
            5,
            Sort.by(Sort.Direction.DESC, "fechaAgregado")
        )

        val libros = libroRepository.findAll(librosPageRequest)

        return libros.map {
                libro ->
            FeedLibroAgregado(
                "libroAgregado",
                libro.fechaAgregado.toString(),
                libro.duenioNombre!!,
                libro.titulo,
                libro.autor,
                libro.imgUrl
            )
        }.toList()
    }

    fun obtenerActividadReciente(): List<FeedActividadReciente> {
        // Quiere que el feed sean los ultimos 5 eventos. Me traigo los ultimos 5 libros y las ultimas 5 reservas.
        val reservasKPI = getReservas()
        val librosKPI = getLibros()

        val feed = (reservasKPI + librosKPI)
            .sortedByDescending { it.fecha } // Asegúrate de que 'fecha' es comparable
            .take(5)

        println(feed)

        return feed
    }
}