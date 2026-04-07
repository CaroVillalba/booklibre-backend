package ar.edu.unsam.phm.domain

import java.time.LocalDate
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id

/////////////////////////////////ENUMS¿/////////////////////////////////

enum class TipoUsuario {
    LECTOR,
    PUBLICADOR,
    LECTOR_PUBLICADOR
}

/////////////////////////////////CLASE USUARIO/////////////////////////////////
@Entity
class Usuario(
    val nombre: String = "",
    var descripcion: String = "",
    var email: String = "",
    var celular: String = "",
    var ciudad: String = "",
    var tipoUsuario: TipoUsuario = TipoUsuario.LECTOR_PUBLICADOR,
    var biblioKarmas: Int = 0,
    var fotoPerfil: String? = "",
    val fechaRegistro: LocalDate = LocalDate.now(),
    val password: String = "DIDNTPUTAPASSWORDMYBAD"
) {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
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

