package ar.edu.unsam.phm.repository.projections

import ar.edu.unsam.phm.domain.Genero
import ar.edu.unsam.phm.domain.Libro
import org.bson.types.ObjectId
import java.time.LocalDate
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
    val data: List<LibroConClicksProjection>,
    val metadata: List<Metadata>
)

data class Metadata(val total: Long)

data class LibroConClicksProjection(
    val id: ObjectId,
    var imgUrl: String,
    var titulo: String,
    val tipo: String,
    var descripcion: String,
    var genero: String,
    var rating: Double?,
    var autor: String,
    var cantidadPaginas: Int,
    var isbn13: String,
    var idioma: String,
    var editorial: String,
    var fechaPublicacion: LocalDate,
    var estado: String,
    var duenioNombre: String,
    var cantidadDeReservas: Int,
    val clickCount: Long
)