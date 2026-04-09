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

@Entity
class Reserva(

    @ManyToOne(fetch = FetchType.LAZY)
    var lector: Usuario,

    @ManyToOne(fetch = FetchType.LAZY)
    val libro: Libro,

    @Column(nullable=false)
    val fechaDesde: LocalDate,

    @Column(nullable=false)
    val fechaHasta: LocalDate,


    @OneToOne(cascade = [CascadeType.ALL])
    var resenia: Resenia? = null,

    @Column(nullable=false)
    var bibliokarmasCalculados: Int = 0



){
    init {
        require(!fechaHasta.isBefore(fechaDesde)){
            "La fecha de final de reserva no puede ser anterior a la fecha de inicio de reserva"
        }

        if(fechaHasta == null)
            throw BusinessException("La fecha de inicio de la reserva no debe estar vacia")

        if(fechaHasta == null)
            throw BusinessException("La fecha de fin de la reserva no debe estar vacia")

    }

    fun diasDeReserva(): Int {
        return ChronoUnit.DAYS.between(fechaDesde, fechaHasta).toInt() + 1
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null

    fun calcularBibliokarmas(): Int {
        val puntosPorDias = diasDeReserva() * 5

        val plusDeLibro = libro.calcularPlus(lector)

        return puntosPorDias + plusDeLibro
    }

    fun fechasPasadas() : Boolean {
        return fechaDesde.isBefore(LocalDate.now())
    }


    fun seSuperpone(otra: Reserva): Boolean {
        return !(fechaHasta.isBefore(otra.fechaDesde) || fechaDesde.isAfter(otra.fechaHasta))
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


    //traer acá la otra validación
    // no está validando que tenga puntaje o texto

    fun agregarReseña(resenia: Resenia) {
        if (this.resenia != null)
            throw BusinessException("Esta reserva ya tiene una reseña")
        if (!estaVencida())
            throw BusinessException("Solo podés reseñar un libro ya devuelto")
        this.resenia = resenia
    }

}