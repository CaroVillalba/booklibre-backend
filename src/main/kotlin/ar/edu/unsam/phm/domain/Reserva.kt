package ar.edu.unsam.phm.domain

import ar.edu.unsam.phm.exception.BusinessException
import jakarta.persistence.CascadeType
import jakarta.persistence.Column
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.ManyToOne
import jakarta.persistence.OneToOne
import org.bson.types.ObjectId
import java.time.LocalDateTime

@Entity
class Reserva(
    @ManyToOne(fetch = FetchType.LAZY)
    var lector: Usuario,

    @Column(nullable = false)
    val libroId: ObjectId,

    @Column(nullable=false)
    val fechaDesde: LocalDate,

    @Column(nullable=false)
    val tituloLibro: String,

    @Column(nullable=false)
    val autorLibro : String,

    val imgUrlLibro : String?,

    @Column(name= "tipo_libro", nullable=false)
    val tipoLibro : String,

    @Column(nullable=false)
    val duenioId : Long,

    val duenioNombre: String?,

    @Column(nullable=false)
    val fechaHasta: LocalDate,

    @OneToOne(fetch = FetchType.LAZY, cascade = [CascadeType.ALL])
    var resenia: Resenia? = null,

    @Column(nullable=false)
    var bibliokarmasCalculados: Int = 0
){
    init {
        require(!fechaHasta.isBefore(fechaDesde)){
            "La fecha de final de reserva no puede ser anterior a la fecha de inicio de reserva"
        }
    }

    fun diasDeReserva(): Int {
        return ChronoUnit.DAYS.between(fechaDesde, fechaHasta).toInt() + 1
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null

    var fechaAgregado: LocalDateTime = LocalDateTime.now() //Esto para el feed

    fun calcularBibliokarmas(libro: Libro): Int {
        val puntosPorDias = diasDeReserva() * 5

        val plusDeLibro = libro.calcularPlus(lector)

        return puntosPorDias + plusDeLibro
    }

    fun fechasPasadas() : Boolean {
        return fechaDesde.isBefore(LocalDate.now())
    }

    fun seSuperponeConRango(desde: LocalDate, hasta: LocalDate): Boolean {
        return !(fechaHasta.isBefore(desde) || fechaDesde.isAfter(hasta))
    }

    fun diasRestantes():Int{
        return ChronoUnit.DAYS.between(LocalDate.now(), fechaHasta).toInt()
    }

    fun estaProximaAVencer(): Boolean{
        val dias = diasRestantes()
        return dias in 0..2
    }

    fun estaActiva(): Boolean {
        val hoy = LocalDate.now()
        return !hoy.isBefore(fechaDesde) && !hoy.isAfter(fechaHasta)
    }

    fun estaVencida(): Boolean {
        return LocalDate.now().isAfter(fechaHasta)
    }

    fun esFutura(): Boolean {
        return !estaActiva() && !estaVencida()
    }

    fun agregarResenia(resenia: Resenia) {
        validarResenia(resenia)
        this.resenia = resenia.apply {
            this.calculatedUsuarioNombre = this.autor.nombre // Precalcula el nombre del autor para evitar un n+1
        }
    }

    fun validarResenia(resenia: Resenia) {
        if (this.resenia != null) throw BusinessException("Esta reserva ya tiene una reseña")
        if (!estaVencida()) throw BusinessException("Solo podés reseñar un libro ya devuelto")
        if (resenia.texto.isBlank()) throw BusinessException("La reseña no puede estar vacía")
        if (resenia.rating < 0 || resenia.rating > 5) throw BusinessException("El puntaje debe estar entre 0 y 5")
    }
}