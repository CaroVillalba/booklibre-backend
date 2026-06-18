package ar.edu.unsam.phm.dto

data class LeaderboardEntryDTO(
    val usuarioId: Long,
    val nombre: String,
    val biblioKarmas: Int
)