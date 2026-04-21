package ar.edu.unsam.phm.dto

import ar.edu.unsam.phm.domain.TipoUsuario

data class RegisterUserDTO (
    val nombre: String,
    val email: String,
    val password: String,
    val tipoUsuario: TipoUsuario,
)