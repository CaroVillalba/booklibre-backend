package ar.edu.unsam.phm.dto

data class LoginUserDTO (
    val email: String,
    val password: String,
    var rememberMe: Boolean = false,
)