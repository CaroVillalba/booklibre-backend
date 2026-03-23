package ar.edu.unsam.phm.dto

import ar.edu.unsam.phm.domain.TipoUsuario

data class UsuarioActualizacionDTO(
    val nombre: String,
    val descripcion: String,
    val email: String,
    val celular: String,
    val ciudad: String,
    val tipoUsuario: TipoUsuario, //También usa a secas el tipo (acá podría dejarse). Ver to do en LibroUsuarioDTO.
    val fotoPerfil: String?
)
