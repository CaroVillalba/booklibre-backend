package ar.edu.unsam.phm.domain

import ar.edu.unsam.phm.dto.LibroUsuarioDTO
import org.springframework.stereotype.Repository
import java.time.LocalDate
import java.time.LocalDateTime


abstract class InMemoryRepository<T : Entity> {
    val elements = mutableMapOf<Int, T>()
    var nextId = 1

    open fun create(item: T) {
        item.id = nextId
        elements[nextId] = item
        nextId += 1
    }

    fun delete(item: T) {
        elements.remove(item.id)
    }

    fun update(item: T) {
        elements[item.id as Int] = item
    }

    fun getById(id: Int?): T? = elements[id]

    fun getIds(): List<Int> = elements.keys.toList()

    fun getSize(): Int = elements.size

    fun getAll(): List<T> = elements.values.toList()

    abstract fun search(value: String): List<T>
}

abstract class Entity(
    open var id: Int? = 0
)





/////////////////////////////////////////////USUARIO REPOSITORY/////////////////////////////////////////////

@Repository
class UsuarioRepository : InMemoryRepository<Usuario>() {


    //TODO: Estas tres funciones de abajo pueden en su lugar usar firstOrNull()

    fun searchByExactUsername(value: String): Usuario? {
        val results = elements.values.filter { it.nombre == value }
        if (results.isNotEmpty()) {
            return results[0]
        } else {
            return null
        }
    }

    fun searchByExactEmail(value: String): Usuario? {
        val results = elements.values.filter { it.email == value }
        if (results.isNotEmpty()) {
            return results[0]
        } else {
            return null
        }
    }

    fun searchByNombre(value: String): Usuario? {
        val results = elements.values.filter { it.nombre == value }
        if (results.isNotEmpty()) {
            return results[0]
        } else {
            return null
        }
    }

    fun searchByUsername(value: String): List<Usuario> {
        return elements.values.filter { it.nombre.contains(value, ignoreCase = true) }
    }

    override fun search(value: String): List<Usuario> {
        return searchByUsername(value)
    }

    fun existsByEmail(email: String): Boolean {
        return elements.values.any { it.email == email }
    }
}



/////////////////////////////////////////////LIBRO REPOSITORY/////////////////////////////////////////////

@Repository
class LibroRepository : InMemoryRepository<Libro>() {

    override fun search(value: String): List<Libro> {
        return elements.values.filter { libro ->
            libro.titulo.contains(value, ignoreCase = true) ||
                    libro.autor.contains(value, ignoreCase = true)
        }
    }


    fun searchConFiltros(
        titulo: String?,
        generos: List<Genero>?,
        paginasMin: Int?,
        paginasMax: Int?,
        isbn: String?,
        prestadoPorUsuario: String?,
        estaDisponible: (Libro) -> Boolean
    ): List<Libro> {
        return elements.values.filter { libro ->
            (titulo.isNullOrBlank() || libro.titulo.contains(titulo, ignoreCase = true) || libro.autor.contains(titulo, ignoreCase = true)) &&
                    (generos.isNullOrEmpty() || libro.genero in generos) &&
                    (paginasMin == null || libro.cantidadPaginas >= paginasMin) &&
                    (paginasMax == null || libro.cantidadPaginas <= paginasMax) &&
                    (isbn.isNullOrBlank() || libro.isbn13.contains(isbn, ignoreCase = true)) &&
                    (prestadoPorUsuario.isNullOrBlank() || libro.duenio?.nombre?.contains(prestadoPorUsuario, ignoreCase = true) ?: false) &&
                    estaDisponible(libro)
        }
    }

    fun searchLibrosPaginadosYOrdenados(
        titulo: String?,
        generos: List<Genero>?,
        paginasMin: Int?,
        paginasMax: Int?,
        isbn: String?,
        prestadoPorUsuario: String?,
        estaDisponible: (Libro) -> Boolean,
        sortBy: String,
        direction: String
    ): List<Libro> {
        val librosFiltrados = searchConFiltros(
            titulo,
            generos,
            paginasMin,
            paginasMax,
            isbn,
            prestadoPorUsuario,
            estaDisponible
        )

        val comparator: Comparator<Libro> = when (sortBy.lowercase()) {
            "titulo" -> compareBy { it.titulo.lowercase() }
            "autor" -> compareBy { it.autor.lowercase() }
            "duenionombre" -> compareBy { it.duenio?.nombre?.lowercase() ?: "" }
            else -> compareBy { it.titulo.lowercase() }
        }

        return if (direction.equals("desc", ignoreCase = true)) {
            librosFiltrados.sortedWith(comparator.reversed())
        } else {
            librosFiltrados.sortedWith(comparator)
        }
    }

    /////////////////////////////////////////////////////////////////////////////////////////////////////////////////

    fun librosDeDuenioFiltradosYOrdenados(
        usuarioId: Int,
        estado: String,
        sortBy: String,
        direction: String
    ): List<LibroUsuarioDTO> {
        val librosDelDuenio = elements.values
            .asSequence()
            .filter { it.duenio?.id == usuarioId }
            .map { libro ->
                LibroUsuarioDTO(
                    id = libro.id,
                    titulo = libro.titulo,
                    imgUrl = libro.imgUrl,
                    autor = libro.autor,
                    genero = libro.genero,
                    disponible = libro.estaDisponibleHoy(),
                    fechaAgregado = libro.fechaAgregado,
                )
            }

        val librosFiltrados = when (estado.uppercase()) {
            "DISPONIBLE" -> librosDelDuenio.filter { it.disponible }
            "PRESTADO" -> librosDelDuenio.filter { !it.disponible }
            else -> librosDelDuenio
        }

        return when (sortBy.lowercase()) {
            "titulo" -> {
                if (direction.equals("desc", ignoreCase = true)) {
                    librosFiltrados.sortedByDescending { it.titulo.lowercase() }
                } else {
                    librosFiltrados.sortedBy { it.titulo.lowercase() }
                }
            }
            "disponibilidad" -> {
                if (direction.equals("desc", ignoreCase = true)) {
                    librosFiltrados.sortedByDescending { it.disponible }
                } else {
                    librosFiltrados.sortedBy { it.disponible }
                }
            }
            "fechaagregado" -> {
                if (direction.equals("desc", ignoreCase = true)) {
                    librosFiltrados.sortedByDescending { it.fechaAgregado }
                } else {
                    librosFiltrados.sortedBy { it.fechaAgregado }
                }
            }
            else -> {
                if (direction.equals("desc", ignoreCase = true)) {
                    librosFiltrados.sortedByDescending { it.fechaAgregado }
                } else {
                    librosFiltrados.sortedBy { it.fechaAgregado }
                }
            }
        }.toList()
    }

    fun tieneLibrosDeDuenio(usuarioId: Int): Boolean{
        return elements.values.any {it -> it.duenio?.id == usuarioId }
    }

}



/////////////////////////////////////////////RESERVA REPOSITORY/////////////////////////////////////////////

@Repository
class ReservaRepository : InMemoryRepository<Reserva>() {



    override fun search(value: String): List<Reserva> {
        return elements.values.filter { reserva ->
            reserva.libro.titulo.contains(value, ignoreCase = true) ||
                    reserva.lector.nombre.contains(value, ignoreCase = true)
        }
    }

    fun reservasDelLibro(libro: Libro): List<Reserva> {
        return libro.reservas
    }

    fun reservasDelUsuario(usuario: Usuario): List<Reserva> {
        return elements.values.filter { it.lector.id == usuario.id }
    }

    fun reservasRecibidas(usuario: Usuario): List<Reserva> {
        return elements.values.filter { it.libro.duenio?.id == usuario.id }
    }

    fun existeReservaSuperpuesta(libro: Libro, desde: LocalDate, hasta: LocalDate): Boolean {
        return reservasDelLibro(libro).any { it.seSuperponeConRango(desde, hasta) }
    }

    fun libroEstaDisponible(libro: Libro, desde: LocalDate, hasta: LocalDate): Boolean {
        return !existeReservaSuperpuesta(libro, desde, hasta)
    }

    fun cantidadReservasDuenio(duenioId: Int): Int {
        return elements.values.count { it.libro.duenio?.id == duenioId }
    }

    fun cantidadReservasDelUsuario(lectorId: Int): Int {
        return elements.values.count { it.lector.id == lectorId }
    }

    fun tieneReservasActivasOFuturas(idUsuario: Int): Boolean {
        val hoy = LocalDate.now()
        return elements.values.any { it ->
            it.lector.id == idUsuario &&
                    !it.fechaHasta.isBefore(hoy)
        }
    }

    //////////////////////////////////////////////////////////////////////////////////////

    fun prestamosPaginadosYOrdenados(
        usuarioId: Int,
        tipo: String,
        busqueda: String?,
        sortBy: String,
        direction: String
    ): List<Reserva> {

        // Filtrar por tipo (prestados A mí vs prestados POR mí) TODO: Ver que seguramente ya tenemos en el repo métodos que hacen esto
        val reservasFiltradas = when (tipo.uppercase()) {
            "PRESTADOS_A_MI" -> elements.values.filter { it.lector.id == usuarioId }
            "PRESTADOS_POR_MI" -> elements.values.filter { it.libro.duenio?.id == usuarioId }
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