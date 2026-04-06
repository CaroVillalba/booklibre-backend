package ar.edu.unsam.phm.domain

import java.time.LocalDate
import jakarta.persistence.Entity

/////////////////////////////////ENUMS¿/////////////////////////////////

enum class TipoUsuario {
    LECTOR,
    PUBLICADOR,
    LECTOR_PUBLICADOR
}

/////////////////////////////////CLASE USUARIO/////////////////////////////////
@Entity
class Usuario(
    val nombre: String,
    var descripcion: String,
    var email: String,
    var celular: String,
    var ciudad: String,
    var tipoUsuario: TipoUsuario,
    var biblioKarmas: Int,
    var fotoPerfil: String?,
    val fechaRegistro: LocalDate = LocalDate.now(),
    val password: String = "DIDNTPUTAPASSWORDMYBAD"
) : Entity() {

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

