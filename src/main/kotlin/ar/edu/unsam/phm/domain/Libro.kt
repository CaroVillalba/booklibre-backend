package ar.edu.unsam.phm.domain

import ar.edu.unsam.phm.exception.BusinessException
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
abstract class Libro {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    open var id: Long? = null
    @Column(length = 256)
    lateinit open var imgUrl: String
    @Column(length = 128)
    lateinit open var titulo: String
    @Column(length = 2048)
    lateinit open var descripcion: String
    lateinit var genero: Genero
    @Column(length = 128)
    lateinit open var autor: String
    open var cantidadPaginas: Int = 0
    @Column(length = 13)
    lateinit open var isbn13: String
    lateinit open var idioma: Idioma
    @Column(length = 128)
    lateinit open var editorial: String
    lateinit open var estado: EstadoLibro
    lateinit open var fechaPublicacion: LocalDate

    @ManyToOne(fetch = FetchType.EAGER) //El dueño siempre se muestra // TODO: Conversar que cambie a Lazy, y no hay practicamente diferencia
    lateinit open var duenio: Usuario //Many to one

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
class LibroComun : Libro() {
    override fun calcularPlus(usuario: Usuario): Int {
        val factor = if (usuario.biblioKarmas < 1000) 5 else 2
        return cantidadPaginas * factor
    }
}

@Entity
class LibroConDedicatoria : Libro() {
    override fun calcularPlus(usuario: Usuario): Int {
        return 200 + (10 * reservas.size)
    }
}

@Entity
class LibroColeccionable : Libro() {
    override fun calcularPlus(usuario: Usuario): Int {
        val quintaParte = ceil(usuario.biblioKarmas / 5.0).toInt()
        return quintaParte + cantidadPaginas
    }
}

class LibroBuilder {
    var libro: Libro = LibroComun()

    fun libroComun(): LibroBuilder {
        libro = LibroComun()
        return this
    }

    fun libroColeccionable(): LibroBuilder {
        libro = LibroColeccionable()
        return this
    }

    fun libroConDedicatoria(): LibroBuilder {
        libro = LibroConDedicatoria()
        return this
    }

    fun propiedades(
        _imgUrl: String,
        _titulo: String,
        _descripcion: String,
        _genero: Genero,
        _autor: String,
        _cantidadPaginas: Int,
        _isbn13: String,
        _idioma: Idioma,
        _editorial: String,
        _fechaPublicacion: LocalDate,
        _estado: EstadoLibro,
        _duenio: Usuario
    ): LibroBuilder {
        libro.imgUrl = _imgUrl
        libro.titulo = _titulo
        libro.descripcion = _descripcion
        libro.genero = _genero
        libro.autor = _autor
        libro.cantidadPaginas = _cantidadPaginas
        libro.isbn13 = _isbn13
        libro.idioma = _idioma
        libro.editorial = _editorial
        libro.fechaPublicacion = _fechaPublicacion
        libro.estado = _estado
        libro.duenio = _duenio
        return this
    }

    fun build(): Libro = libro
}