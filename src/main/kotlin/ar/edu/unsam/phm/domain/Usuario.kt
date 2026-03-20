package ar.edu.unsam.phm.domain

import java.time.LocalDate

/////////////////////////////////ENUMS¿/////////////////////////////////

enum class TipoUsuario {
    LECTOR,
    PUBLICADOR,
    LECTOR_PUBLICADOR
}

/////////////////////////////////CLASE USUARIO/////////////////////////////////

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
) : Entity()

