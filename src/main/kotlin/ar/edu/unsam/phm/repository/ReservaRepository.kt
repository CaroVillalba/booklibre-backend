package ar.edu.unsam.phm.repository

import ar.edu.unsam.phm.domain.Reserva
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.repository.CrudRepository
import org.springframework.stereotype.Repository
import java.time.LocalDate

@Repository
interface ReservaRepository : JpaRepository<Reserva, Long> {

    fun findByLibroTituloContainingIgnoreCase(
        titulo: String,
    ): List<Reserva>
//
//    fun search(value: String): List<Reserva> {
//        return elements.values.filter { reserva ->
//            reserva.libro.titulo.contains(value, ignoreCase = true) ||
//                    reserva.lector.nombre.contains(value, ignoreCase = true)
//        }
//    }

    fun findByLibroId(libroId: Long): List<Reserva>

//    fun reservasDelLibro(libro: Libro): List<Reserva> {
//        return libro.reservas
//    }

    fun findByLectorId(lectorId: Long): List<Reserva>


//    fun reservasDelUsuario(usuario: Usuario): List<Reserva> {
//        return elements.values.filter { it.lector.id == usuario.id }
//    }

    fun findByLibroDuenioId(duenioId: Long): List<Reserva>
//
//    fun reservasRecibidas(usuario: Usuario): List<Reserva> {
//        return elements.values.filter { it.libro.duenio?.id == usuario.id }
//    }
//
//    fun existeReservaSuperpuesta(libro: Libro, desde: LocalDate, hasta: LocalDate): Boolean {
//        return reservasDelLibro(libro).any { it.seSuperponeConRango(desde, hasta) }
//    }
//
//    fun libroEstaDisponible(libro: Libro, desde: LocalDate, hasta: LocalDate): Boolean {
//        return !existeReservaSuperpuesta(libro, desde, hasta)
//    }

    fun countByLectorId(lectorId: Long): Int

//    fun cantidadReservasDuenio(duenioId: Long): Int {
//        return elements.values.count { it.libro.duenio?.id == duenioId }
//    }

    fun countByLibroDuenioId(duenioId: Long): Int

//    fun cantidadReservasDelUsuario(lectorId: Long): Int {
//        return elements.values.count { it.lector.id == lectorId }
//    }

    fun existsByLibroIdAndFechaDesdeLessThanEqualAndFechaHastaGreaterThanEqual(
        libroId: Long,
        hasta: LocalDate,
        desde: LocalDate
    ): Boolean


//    fun tieneReservasActivasOFuturas(idUsuario: Int): Boolean {
//        val hoy = LocalDate.now()
//        return elements.values.any { it ->
//            it.lector.id == idUsuario &&
//                    !it.fechaHasta.isBefore(hoy)
//        }
//    }

    fun existsByLectorIdAndFechaHastaGreaterThanEqual(lectorId: Long, fecha: LocalDate): Boolean

    fun prestamosPaginadosYOrdenados(
        usuarioId: Long,
        tipo: String,
        busqueda: String?,
        sortBy: String,
        direction: String
    ): List<Reserva> {

        // Filtrar por tipo (prestados A mí vs prestados POR mí)
        val reservasFiltradas = when (tipo.uppercase()) {
            "PRESTADOS_A_MI" -> findByLectorId(usuarioId)
            "PRESTADOS_POR_MI" -> findByLibroDuenioId(usuarioId)
            else -> emptyList()
        }

        // Filtrar por búsqueda (título o autor)
        val reservasConBusqueda = if (busqueda.isNullOrBlank()) {
            reservasFiltradas
        } else {
            reservasFiltradas.filter { reserva ->
                reserva.libro.titulo.contains(busqueda, ignoreCase = true) ||
                        reserva.libro.autor.contains(busqueda, ignoreCase = true)
            }
        }

        // Ordenar
        val comparator: Comparator<Reserva> = when (sortBy.lowercase()) {
            "fechadesde" -> compareBy { it.fechaDesde }
            "fechahasta" -> compareBy { it.fechaHasta }
            "titulolibro" -> compareBy { it.libro.titulo.lowercase() }
            else -> compareBy { it.fechaDesde }
        }

        return if (direction.equals("desc", ignoreCase = true)) {
            reservasConBusqueda.sortedWith(comparator.reversed())
        } else {
            reservasConBusqueda.sortedWith(comparator)
        }
    }

}