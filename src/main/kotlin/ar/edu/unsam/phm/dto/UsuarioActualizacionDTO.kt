package ar.edu.unsam.phm.dto

import ar.edu.unsam.phm.domain.TipoUsuario

data class UsuarioActualizacionDTO(
    val nombre: String,
    val descripcion: String,
    val email: String,
    val celular: String,
    val ciudad: String,
    val tipoUsuario: TipoUsuario,
    val fotoPerfil: String?
)
