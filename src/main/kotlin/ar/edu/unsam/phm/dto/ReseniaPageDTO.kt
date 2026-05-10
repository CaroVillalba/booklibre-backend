package ar.edu.unsam.phm.dto

data class ReseniaPageDTO(
    val totalElements: Int,
    val totalPages: Int,
    val size: Int,
    val pageNumber: Int,
    val reseniaList: List<ReseniaDTO>
)