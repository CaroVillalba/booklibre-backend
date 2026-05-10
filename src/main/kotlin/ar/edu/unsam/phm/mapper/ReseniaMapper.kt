package ar.edu.unsam.phm.mapper

import ar.edu.unsam.phm.domain.Resenia
import ar.edu.unsam.phm.dto.ReseniaDTO
import ar.edu.unsam.phm.dto.ReseniaPageDTO
import org.springframework.data.domain.Page

object ReseniaMapper {
    fun toDTO(resenia: Resenia): ReseniaDTO = ReseniaDTO(
        rating = resenia.rating,
        texto = resenia.texto,
        fecha = resenia.fecha.toString(),
        autorNombre = resenia.autor.nombre
    )

    fun toPageDTO(resenias: Page<Resenia>) = ReseniaPageDTO(
        totalElements = resenias.totalElements.toInt(),
        totalPages = resenias.totalPages,
        size = resenias.size,
        pageNumber = resenias.number,
        reseniaList = resenias.content.toMutableList()
            .map { toDTO(it) } //TODO idealmente esto deberia ser filtrado en el query
    )
}