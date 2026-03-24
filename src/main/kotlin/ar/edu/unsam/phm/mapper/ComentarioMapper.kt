/*
package ar.edu.unsam.phm.mapper

import ar.edu.unsam.phm.domain.Comentario
import ar.edu.unsam.phm.dto.ComentarioDTO

object ComentarioMapper {

    fun toDTO(comentario: Comentario): ComentarioDTO {
        return ComentarioDTO(
            comentario.id,
            comentario.puntaje,
            comentario.texto,
            comentario.fecha,
            comentario.autor.id,
            comentario.libro.id
        )
    }

    fun listToDTO(comentarioList: List<Comentario>): List<ComentarioDTO> {
        return comentarioList.map { toDTO(it) }
    }
}*/
