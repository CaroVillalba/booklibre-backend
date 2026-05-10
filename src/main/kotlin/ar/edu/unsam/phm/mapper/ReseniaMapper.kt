package ar.edu.unsam.phm.mapper

/*
object ReseñaMapper {
    fun toDTO(resenia: Resenia): ReseñaDTO = ReseñaDTO(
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
        reseniaList = resenias.content.toMutableList().map { toDTO(it) } //TODO idealmente esto deberia ser filtrado en el query
    )
}
*/