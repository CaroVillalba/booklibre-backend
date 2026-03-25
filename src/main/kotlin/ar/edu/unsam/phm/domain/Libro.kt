package ar.edu.unsam.phm.domain

import com.fasterxml.jackson.annotation.JsonIgnore
import com.fasterxml.jackson.annotation.JsonSubTypes
import com.fasterxml.jackson.annotation.JsonTypeInfo
import java.time.LocalDate
import kotlin.math.ceil

/////////////////////////////////ENUMS/////////////////////////////////

enum class EstadoLibro {
    EXCELENTE,
    MUY_BUENO,
    BUENO,
    REGULAR,
    MALO
}

enum class Genero {
    DRAMA,
    CIENCIA_FICCION,
    ROMANCE,
    AUTOAYUDA,
    DISENO,
    LITERATURA
}

enum class Idioma {
    FRANCES,
    ESPANOL,
    INGLES,
    PORTUGUES
}

////////////////////////////////CLASE LIBRO/////////////////////////////////


@JsonTypeInfo(
    use = JsonTypeInfo.Id.NAME,
    include = JsonTypeInfo.As.PROPERTY,
    property = "tipo"
)
@JsonSubTypes(
    JsonSubTypes.Type(value = LibroComun::class, name = "COMUN"),
    JsonSubTypes.Type(value = LibroConDedicatoria::class, name = "DEDICATORIA"),
    JsonSubTypes.Type(value = LibroColeccionable::class, name = "COLECCIONABLE")
)

abstract class Libro(
    var imgUrl: String,
    var titulo: String,
    var descripcion: String,
    var genero: Genero,
    var autor: String,
    var cantidadPaginas: Int,
    var isbn13: String,
    var idioma: Idioma,
    var editorial: String,
    var fechaPublicacion: LocalDate,
    var estado: EstadoLibro,
    @JsonIgnore // Para que Jackson no lo busque en el JSON
    var duenio: Usuario? = null,
    val reservas: MutableList<Reserva> = mutableListOf(),
    val fechaAgregado: LocalDate = LocalDate.now()
) : Entity() {

    fun agregarReserva(reserva: Reserva) {
        reservas.add(reserva)
    }

    fun estaDisponibleHoy() : Boolean {
        val hoy = LocalDate.now()
        return reservas.none {it.seSuperponeConRango(hoy,hoy)}
    }

    fun tieneReservasFuturas(): Boolean{
        return reservas.any {it.esFutura()}
    }

    abstract fun calcularPlus(usuario: Usuario): Int

    // Devuelve las reseñas del libro filtrando las reservas que tienen reseña no nula.
    // Reseña vive dentro de Reserva — no tiene repositorio propio ya que no tiene
    // identidad independiente fuera del contexto de su reserva.
    fun reseñas(): List<Reseña> = reservas.filter { it.reseña != null }.mapNotNull { it.reseña }

    // El rating se calcula dinámicamente desde las reseñas — no existe como campo mutable.
    // Esto evita tener dos fuentes de verdad para el mismo dato.
    fun ratingPromedio(): Double? {
        val ratings = reseñas().map { it.rating }
        return if (ratings.isEmpty()) null else ratings.average()
    }
}

/////////////////////////////////TEMPLATE/////////////////////////////////

class LibroComun(
    imgUrl: String,
    titulo: String,
    descripcion: String,
    genero: Genero,
    autor: String,
    cantidadPaginas: Int,
    isbn13: String,
    idioma: Idioma,
    editorial: String,
    fechaPublicacion: LocalDate,
    estado: EstadoLibro,
    duenio: Usuario? = null
) : Libro(imgUrl, titulo, descripcion, genero, autor, cantidadPaginas, isbn13, idioma, editorial, fechaPublicacion, estado, duenio) {

    override fun calcularPlus(usuario: Usuario): Int {
        val factor = if (usuario.biblioKarmas < 1000) 5 else 2
        return cantidadPaginas * factor
    }
}

class LibroConDedicatoria(
    imgUrl: String,
    titulo: String,
    descripcion: String,
    genero: Genero,
    autor: String,
    cantidadPaginas: Int,
    isbn13: String,
    idioma: Idioma,
    editorial: String,
    fechaPublicacion: LocalDate,
    estado: EstadoLibro,
    duenio: Usuario? = null
) : Libro(imgUrl, titulo, descripcion, genero, autor, cantidadPaginas, isbn13, idioma, editorial, fechaPublicacion, estado, duenio) {

    override fun calcularPlus(usuario: Usuario): Int {
        return 200 + (10 * reservas.size)
    }
}

class LibroColeccionable(
    imgUrl: String,
    titulo: String,
    descripcion: String,
    genero: Genero,
    autor: String,
    cantidadPaginas: Int,
    isbn13: String,
    idioma: Idioma,
    editorial: String,
    fechaPublicacion: LocalDate,
    estado: EstadoLibro,
    duenio: Usuario? = null
) : Libro(imgUrl, titulo, descripcion, genero, autor, cantidadPaginas, isbn13, idioma, editorial, fechaPublicacion, estado, duenio) {

    override fun calcularPlus(usuario: Usuario): Int {
        val quintaParte = ceil(usuario.biblioKarmas / 5.0).toInt()
        return quintaParte + cantidadPaginas
    }
}