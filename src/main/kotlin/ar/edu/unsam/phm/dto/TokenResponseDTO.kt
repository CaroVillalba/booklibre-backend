package ar.edu.unsam.phm.dto

data class TokenResponseDTO(
    val accessToken: String,
    val refreshToken: String
)