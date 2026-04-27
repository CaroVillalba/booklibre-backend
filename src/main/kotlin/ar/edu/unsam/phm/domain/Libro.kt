package ar.edu.unsam.phm.domain

import ar.edu.unsam.phm.exception.BusinessException
import com.fasterxml.jackson.annotation.JsonProperty
import com.fasterxml.jackson.annotation.JsonSubTypes
import com.fasterxml.jackson.annotation.JsonTypeInfo
import jakarta.persistence.CascadeType
import jakarta.persistence.Column
import java.time.LocalDate
import kotlin.math.ceil
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Inheritance
import jakarta.persistence.InheritanceType
import jakarta.persistence.ManyToOne
import jakarta.persistence.OneToMany
import jakarta.persistence.Table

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

@Entity
@Table(name = "libro")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE) //Se elige SINGLE_TABLE porque todos los tipos de libro comparten los mismos tipos de dato
abstract class Libro (
    @Column(length = 256) open var imgUrl: String,
    @Column(length = 128) open var titulo: String,
    @Column(length = 2048) open var descripcion: String,
    var genero: Genero,
    @Column(length = 128) open var autor: String,
    open var cantidadPaginas: Int = 0,
    @Column(length = 13) open var isbn13: String,
    open var idioma: Idioma,
    @Column(length = 128) open var editorial: String,
    open var fechaPublicacion: LocalDate,
    open var estado: EstadoLibro,
    //El dueño siempre se muestra // TODO: Conversar que cambie a Lazy, y no hay practicamente diferencia. De mis libros y
    @field:JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @ManyToOne(fetch = FetchType.LAZY)
    open var duenio: Usuario? = null, //Many to one
    @Column(nullable = false)
    open var activo: Boolean = true,
){
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    open var id: Long? = null

    //TODO: Ver el cascade all
    @OneToMany(mappedBy = "libro", fetch = FetchType.LAZY, cascade = [CascadeType.ALL])
    open val reservas: MutableList<Reserva> = mutableListOf() //One to many

    open var fechaAgregado: LocalDate = LocalDate.now()

    // NUEVA COLUMNA: Rating promedio persistido en la base de datos
    @Column(nullable = true)
    open var ratingPromedio: Double? = null

    fun agregarReserva(reserva: Reserva) = reservas.add(reserva)

    fun estaDisponibleHoy(): Boolean {
        val hoy = LocalDate.now()
        return reservas.none { it.seSuperponeConRango(hoy, hoy) }
    }

    fun tieneReservasFuturas(): Boolean = reservas.any { it.esFutura() }

    abstract fun calcularPlus(usuario: Usuario): Int

    fun resenias(): List<Resenia> = reservas.filter { it.resenia != null }.mapNotNull { it.resenia }

    // Método para recalcular el rating promedio basado en las reseñas
    fun recalcularRatingPromedio() {
        val ratings = resenias().map { it.rating }
        ratingPromedio = if (ratings.isEmpty()) null else ratings.average()
    }

    fun validar() {
        if (titulo.isBlank()) throw BusinessException("El título es obligatorio")
        if (autor.isBlank()) throw BusinessException("El autor es obligatorio")
        if (isbn13.length != 13 || !isbn13.all { it.isDigit() }) {
            throw BusinessException("El ISBN13 debe tener exactamente 13 dígitos numéricos")
        }
        if (cantidadPaginas <= 0) {
            throw BusinessException("La cantidad de páginas debe ser mayor a 0")
        }
        if (imgUrl.isBlank()) throw BusinessException("La URL de la imagen es obligatoria")
        if (editorial.isBlank()) throw BusinessException("La editorial es obligatoria")
        if (fechaPublicacion.isAfter(LocalDate.now())) {
            throw BusinessException("La fecha de publicación no puede ser posterior a hoy")
        }
    }
}

/////////////////////////////////TEMPLATE/////////////////////////////////
@Entity
class LibroComun(
    imgUrl: String,
    titulo: String,
    descripcion: String,
    genero: Genero,
    autor: String,
    cantidadPaginas: Int = 0,
    isbn13: String,
    idioma: Idioma,
    editorial: String,
    fechaPublicacion: LocalDate,
    estado: EstadoLibro,
    duenio: Usuario? = null
) : Libro(imgUrl, titulo, descripcion, genero, autor, cantidadPaginas, isbn13, idioma,  editorial, fechaPublicacion, estado, duenio) {
    override fun calcularPlus(usuario: Usuario): Int {
        val factor = if (usuario.biblioKarmas < 1000) 5 else 2
        return cantidadPaginas * factor
    }
}

@Entity
class LibroConDedicatoria(
    imgUrl: String,
    titulo: String,
    descripcion: String,
    genero: Genero,
    autor: String,
    cantidadPaginas: Int = 0,
    isbn13: String,
    idioma: Idioma,
    editorial: String,
    fechaPublicacion: LocalDate,
    estado: EstadoLibro,
    duenio: Usuario? = null
) : Libro(imgUrl, titulo, descripcion, genero, autor, cantidadPaginas, isbn13, idioma,  editorial, fechaPublicacion, estado, duenio) {
    override fun calcularPlus(usuario: Usuario): Int {
        return 200 + (10 * reservas.size)
    }
}

@Entity
class LibroColeccionable(
    imgUrl: String,
    titulo: String,
    descripcion: String,
    genero: Genero,
    autor: String,
    cantidadPaginas: Int = 0,
    isbn13: String,
    idioma: Idioma,
    editorial: String,
    fechaPublicacion: LocalDate,
    estado: EstadoLibro,
    duenio: Usuario? = null
) : Libro(imgUrl, titulo, descripcion, genero, autor, cantidadPaginas, isbn13, idioma,  editorial, fechaPublicacion, estado, duenio) {
    override fun calcularPlus(usuario: Usuario): Int {
        val quintaParte = ceil(usuario.biblioKarmas / 5.0).toInt()
        return quintaParte + cantidadPaginas
    }
}