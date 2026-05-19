package ar.edu.unsam.phm.dto

import ar.edu.unsam.phm.domain.ReseniaEmbebida
import java.time.LocalDate

data class LibroDetalleDTO(
    val id: String,
    val imgUrl: String,
    val titulo: String,
    val tipo: String,
    val descripcion: String,
    val genero: String,
    val rating: Double?,
    val autor: String,
    val cantidadPaginas: Int,
    val isbn13: String,
    val idioma: String,
    val editorial: String,
    val fechaPublicacion: LocalDate,
    val estado: String,
    val duenioId: Long?,
    val duenioNombre: String,
    var bibliokarma: Int,
    val resenias: List<ReseniaEmbebida>
)
