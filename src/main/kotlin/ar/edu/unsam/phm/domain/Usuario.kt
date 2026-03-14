package ar.edu.unsam.phm.domain

class Usuario(
    val nombre: String,
    var descripcion: String,
    var email: String,
    var celular: Int,
    var ciudad: String,
    var tipoUsuario: TipoUsuario,
    var biblioKarmas: Int
) : Entity()

enum class TipoUsuario {
    LECTOR,
    PUBLICADOR,
    LECTOR_PUBLICADOR
}