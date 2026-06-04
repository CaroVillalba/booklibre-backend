package ar.edu.unsam.phm.repository.projections

import java.time.LocalDate

data class LibroUsuarioPaginadoProjection(
    val data: List<LibroUsuarioProjection>,
    val metadata: List<Metadata>
) {
    data class Metadata(val total: Long)

    data class LibroUsuarioProjection(
        val id: String,
        val titulo: String,
        val imgUrl: String,
        val autor: String,
        val genero: String,
        val fechaAgregado: LocalDate,
        var clickCount: Long,
        val estaDisponible: Boolean
    )
}