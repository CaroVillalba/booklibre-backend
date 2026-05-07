package ar.edu.unsam.phm.domain

import ar.edu.unsam.phm.exception.BusinessException
import org.bson.types.ObjectId
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.mapping.Document


@Document(collection = "reservas")
class Reserva(
    var lectorId: Long,

    val fechaDesde: LocalDate,
    val fechaHasta: LocalDate,

    var resenia: Resenia? = null,

    var bibliokarmasCalculados: Int = 0
){
    init {
        require(!fechaHasta.isBefore(fechaDesde)){
            "La fecha de final de reserva no puede ser anterior a la fecha de inicio de reserva"
        }
    }

    @Id
    open var id: ObjectId? = null

    fun diasDeReserva(): Int = ChronoUnit.DAYS.between(fechaDesde, fechaHasta).toInt() + 1

    fun calcularBibliokarmas(libro: Libro, lector: Usuario): Int {
        val puntosPorDias = diasDeReserva() * 5
        val plusDeLibro = libro.calcularPlus(lector)
        return puntosPorDias + plusDeLibro
    }

    fun fechasPasadas() : Boolean = fechaDesde.isBefore(LocalDate.now())

    fun seSuperponeConRango(desde: LocalDate, hasta: LocalDate): Boolean = !(fechaHasta.isBefore(desde) || fechaDesde.isAfter(hasta))

    fun diasRestantes():Int = ChronoUnit.DAYS.between(LocalDate.now(), fechaHasta).toInt()

    fun estaProximaAVencer(): Boolean = diasRestantes() in 0..2

    fun estaActiva(): Boolean {
        val hoy = LocalDate.now()
        return !hoy.isBefore(fechaDesde) && !hoy.isAfter(fechaHasta)
    }

    fun estaVencida(): Boolean = LocalDate.now().isAfter(fechaHasta)

    fun esFutura(): Boolean = !estaActiva() && !estaVencida()

    fun agregarResenia(resenia: Resenia) {
        if (this.resenia != null) throw BusinessException("Esta reserva ya tiene una reseña")
        if (!estaVencida()) throw BusinessException("Solo podés reseñar un libro ya devuelto")
        if (resenia.texto.isBlank()) throw BusinessException("La reseña debe contener texto")

        this.resenia = resenia
    }
}