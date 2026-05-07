package ar.edu.unsam.phm.mapper

import ar.edu.unsam.phm.domain.Resenia
import ar.edu.unsam.phm.dto.ReseniaPageDTO
import ar.edu.unsam.phm.dto.ReseñaDTO
import org.springframework.data.domain.Page

object ReseñaMapper {
    fun toDTO(resenia: Resenia): ReseñaDTO = ReseñaDTO(
        rating = resenia.rating,
        texto = resenia.texto,
        fecha = resenia.fecha.toString(),
        autorNombre = resenia.calculatedUsuarioNombre
    )

    fun toPageDTO(resenias: Page<Resenia>) = ReseniaPageDTO(
        totalElements = resenias.totalElements.toInt(),
        totalPages = resenias.totalPages,
        size = resenias.size,
        pageNumber = resenias.number,
        reseniaList = resenias.content.toMutableList().map { toDTO(it) }
    )
}