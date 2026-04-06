package ar.edu.unsam.phm.domain

import ar.edu.unsam.phm.exception.BusinessException
import com.fasterxml.jackson.annotation.JsonIgnore
import com.fasterxml.jackson.annotation.JsonSubTypes
import com.fasterxml.jackson.annotation.JsonTypeInfo
import jakarta.persistence.CascadeType
import jakarta.persistence.Column
import java.time.LocalDate
import kotlin.math.ceil
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.Id
import jakarta.persistence.Inheritance
import jakarta.persistence.InheritanceType
import jakarta.persistence.ManyToOne
import jakarta.persistence.OneToMany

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
@Inheritance(strategy = InheritanceType.JOINED)
abstract class Libro {
    @Id
    @GeneratedValue
    open var id: Long? = null

    @Column(length=256)
    open var imgUrl: String? = null

    @Column(length=128)
    open var titulo: String? = null

    @Column(length=2048)
    open var descripcion: String? = null

    @Column(length=128)
    open var autor: String? = null

    open var cantidadPaginas: Int? = null

    @Column(length=13)
    open var isbn13: String? = null

    @Column(length=128)
    open var editorial: String? = null

    open var fechaPublicacion: LocalDate? = null
    open var fechaAgregado: LocalDate? = LocalDate.now()

    //Enums
    open var genero: Genero? = null
    open var idioma: Idioma? = null
    open var estado: EstadoLibro? = null

    //Relacionales (OTM o MTO)
    @ManyToOne(fetch = FetchType.LAZY, cascade = [CascadeType.ALL])
    open var duenio: Usuario? = null //Many to one
    @OneToMany(fetch = FetchType.LAZY, cascade = [CascadeType.ALL])
    open val reservas: MutableList<Reserva> = mutableListOf() //One to many

    fun agregarReserva(reserva: Reserva) = reservas.add(reserva)

    fun estaDisponibleHoy() : Boolean {
        val hoy = LocalDate.now()
        return reservas.none {it.seSuperponeConRango(hoy,hoy)}
    }

    fun tieneReservasFuturas(): Boolean = reservas.any {it.esFutura()}

    abstract fun calcularPlus(usuario: Usuario): Int

    fun reseñas(): List<Reseña> = reservas.filter { it.reseña != null }.mapNotNull { it.reseña }

    fun ratingPromedio(): Double? {
        val ratings = reseñas().map { it.rating }
        return if (ratings.isEmpty()) null else ratings.average()
    }

    fun validar() {
        if (titulo.isNullOrBlank()) throw BusinessException("El título es obligatorio")
        if (autor.isNullOrBlank()) throw BusinessException("El autor es obligatorio")
        if (isbn13 == null || isbn13?.length != 13 || !isbn13!!.all { it.isDigit() }) {
            throw BusinessException("El ISBN13 debe tener exactamente 13 dígitos numéricos")
        }
        if (cantidadPaginas == null || cantidadPaginas!! <= 0) {
            throw BusinessException("La cantidad de páginas debe ser mayor a 0")
        }
        if (imgUrl.isNullOrBlank()) throw BusinessException("La URL de la imagen es obligatoria")
        if (editorial.isNullOrBlank()) throw BusinessException("La editorial es obligatoria")
        if (fechaPublicacion.isAfter(LocalDate.now())) {
            throw BusinessException("La fecha de publicación no puede ser posterior a hoy")
        }
    }
}

/////////////////////////////////TEMPLATE/////////////////////////////////
@Entity
class LibroComun: Libro() {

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