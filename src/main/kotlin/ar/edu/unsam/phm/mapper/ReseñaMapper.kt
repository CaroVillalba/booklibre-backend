package ar.edu.unsam.phm.mapper

import ar.edu.unsam.phm.domain.Resenia
import ar.edu.unsam.phm.dto.ReseñaDTO

object ReseñaMapper {
    fun toDTO(resenia: Resenia): ReseñaDTO = ReseñaDTO(
        rating = resenia.rating,
        texto = resenia.texto,
        fecha = resenia.fecha.toString(),
        autorNombre = resenia.autor.nombre
    )
}