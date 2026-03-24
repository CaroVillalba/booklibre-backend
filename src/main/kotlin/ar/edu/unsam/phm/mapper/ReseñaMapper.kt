package ar.edu.unsam.phm.mapper

import ar.edu.unsam.phm.domain.Reseña
import ar.edu.unsam.phm.dto.ReseñaDTO

object ReseñaMapper {
    fun toDTO(reseña: Reseña): ReseñaDTO = ReseñaDTO(
        rating = reseña.rating,
        texto = reseña.texto,
        fecha = reseña.fecha.toString(),
        autorNombre = reseña.autor.nombre
    )
}