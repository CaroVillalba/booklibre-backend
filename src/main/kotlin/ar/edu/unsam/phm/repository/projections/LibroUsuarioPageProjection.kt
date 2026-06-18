package ar.edu.unsam.phm.repository.projections

import ar.edu.unsam.phm.domain.Libro
import org.bson.types.ObjectId
import java.time.LocalDateTime

//Se recicla este objeto para todas las veces que tengamos que usar aggregate con paginacion
data class LibroUsuarioPageProjection(
    val data: List<LibroUsuarioProjection>,
    val metadata: List<Metadata>
) {
    data class LibroUsuarioProjection(
        val id: String,
        val titulo: String,
        val imgUrl: String,
        val autor: String,
        val genero: String,
        val fechaAgregado: LocalDateTime,
        var clickCount: Long,
        val estaDisponible: Boolean
    )
}

data class LibroHomePageProjection(
    val data: List<Libro>,
    val metadata: List<Metadata>
)

data class Metadata(val total: Long)

data class ClickCountProjection(
    val _id: ObjectId,
    val cantidadClicks: Long
)