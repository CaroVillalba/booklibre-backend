package ar.edu.unsam.phm.dto

import com.fasterxml.jackson.annotation.JsonView
import java.time.LocalDate
import org.springframework.data.annotation.Transient

interface VistaPublica
interface VistaInterna

data class LibroDTO(
    var imgUrl: String,
    var titulo: String,
    var tipo: String,
    var descripcion: String,
    var genero: String,
    var rating: Double?, // null cuando el libro no tiene reseñas todavía
    var autor: String,
    var cantidadPaginas: Int,
    var isbn13: String,
    var idioma: String,
    var editorial: String,
    var fechaPublicacion: LocalDate,
    var estado: String,
    var duenioNombre: String,
) {
    @Transient
    var id: String = ""

    @Transient
    var bibliokarma: Int = 0

    @JsonView(VistaInterna::class)
    var cantidadDeReservas: Int = 0
}