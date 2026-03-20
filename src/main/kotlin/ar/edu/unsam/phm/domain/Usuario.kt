package ar.edu.unsam.phm.domain

import java.time.LocalDate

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

    fun sumarBibliokarmas(puntos: Int) {
        biblioKarmas += puntos
    }
}

enum class TipoUsuario {
    LECTOR,
    PUBLICADOR,
    LECTOR_PUBLICADOR
}