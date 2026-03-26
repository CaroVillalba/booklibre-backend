package ar.edu.unsam.phm.domain

import ar.edu.unsam.phm.dto.LibroUsuarioDTO
import org.springframework.stereotype.Repository
import java.time.LocalDate
import java.time.LocalDateTime

// Repositorio para cada una de las entidades.
// Deberia haber una entidad global de cada tipo de repositorio, y en este se deben
// guardar todas las entidades disponibles.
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

//FORMALISMO TODO: fijarse que esto esta comentado. Comentar con el grupo y después eliminarlo.
//Tomar en cuenta que borrar este repo implica que Reseña es una entidad que vive por y para Reserva

/*@Repository
class ReseñaRepository : InMemoryRepository<Reseña>() {
    override fun search(value: String): List<Reseña> {
        return elements.values.toList()
    }

    fun comentariosDelLibro(libro: Libro): List<Reseña> {
        return elements.values.filter { it.libro.id == libro.id }
    }
}*/

//TODO: Estas tres funciones de abajo pueden en su lugar usar firstOrNull()

@Repository
class UsuarioRepository : InMemoryRepository<Usuario>() {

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

@Repository
class LibroRepository : InMemoryRepository<Libro>() {

    override fun search(value: String): List<Libro> {
        return elements.values.filter { libro ->
            libro.titulo.contains(value, ignoreCase = true) ||
                    libro.autor.contains(value, ignoreCase = true)
        }
    }

    fun searchByTitulo(value: String): Libro? {
        return elements.values.find { libro -> libro.titulo.contains(value, ignoreCase = true) }
    }

    // La disponibilidad y el filtro por usuario prestador se delegan al llamador
    // (LibroService), que tiene acceso a ReservaRepository. El repositorio solo
    // filtra por los atributos propios del libro.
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
                    estaDisponible(libro) // Filtrado de una pasada
        }
    }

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

@Repository
class ReservaRepository : InMemoryRepository<Reserva>() {

    // Al persistir una reserva, la sincronizamos en la lista del libro para que
    // libro.reservas esté siempre en sync y ratingPromedio() funcione correctamente.
   /* override fun create(item: Reserva) {
        super.create(item)
        item.libro.agregarReserva(item)
    }*/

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

    // Reservas de libros cuyo dueño es el usuario (préstamos recibidos por él)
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

    //TODO: Se comenta porque es redundante ahora que existe un ratingPromedio en Libro. Además, creo que está bueno
    //quitarle un poco de carga al repo de Reserva. Por no hablar de que además creo yo tiene más sentido que
    //sea el Libro el que conozca su promedio de rating ahora que conoce la lista de reservas.

//    fun ratingPromedio(libro: Libro): Double {
//        val ratings = reservasDelLibro(libro)
//            .mapNotNull { it.reseña?.rating }
//
//        if (ratings.isEmpty()) return 0.0
//
//        return ratings.average()
//    }

    fun tieneReservasActivasOFuturas(idUsuario: Int): Boolean {
        val hoy = LocalDate.now()
        return elements.values.any { it ->
            it.lector.id == idUsuario &&
                    !it.fechaHasta.isBefore(hoy)
        }
    }
}