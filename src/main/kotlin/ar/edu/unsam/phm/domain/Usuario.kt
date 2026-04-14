package ar.edu.unsam.phm.domain

import jakarta.persistence.Column
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import jakarta.persistence.Entity
import jakarta.validation.constraints.NotNull
import java.time.LocalDate

/////////////////////////////////ENUMS¿/////////////////////////////////

enum class TipoUsuario {
    LECTOR,
    PUBLICADOR,
    LECTOR_PUBLICADOR
}

/////////////////////////////////CLASE USUARIO/////////////////////////////////

@Entity
@Table(name="usuarios")
class Usuario(
    @Column(nullable=false)
    var nombre: String,

    @Column(nullable=false)
    var descripcion: String,

    @Column(nullable=false, unique=true)
    var email: String,

    @Column(nullable=false)
    var celular: String,

    @Column(nullable=false)
    var ciudad: String,

    @Enumerated(EnumType.STRING)
    @Column(nullable=false)
    var tipoUsuario: TipoUsuario,

    @field:NotNull
    @Column(nullable=false)
    var biblioKarmas: Int = 0, // Valor inicial para evitar nulos al crear el objeto

    @Column
    var fotoPerfil: String?,

    @Column(nullable=false)
    val fechaRegistro: LocalDate = LocalDate.now(),

    @Column(nullable=false)
    val password: String
){
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null

    fun realizarReserva(libro: Libro, desde: LocalDate, hasta: LocalDate): Reserva {
        val nuevaReserva = Reserva(this, libro, desde, hasta)

        val puntos = nuevaReserva.calcularBibliokarmas()

        nuevaReserva.bibliokarmasCalculados = puntos
        libro.agregarReserva(nuevaReserva)

        this.sumarBibliokarmas(puntos)

        return nuevaReserva
    }

    fun sumarBibliokarmas(puntos: Int) {
        biblioKarmas += puntos
    }
}

