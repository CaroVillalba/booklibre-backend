package ar.edu.unsam.phm.security

data class UserPrincipal(
    val email: String,
    val id: Long,
    val roles: String
)