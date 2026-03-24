package ar.edu.unsam.phm.dto

data class LibroDTO(
    val id: Int?,
    val imgUrl: String,
    val titulo: String,
    val tipo: String,
    val descripcion: String,
    val genero: String,
    val rating: Double, // antes Double? — ratingPromedio() siempre devuelve un valor (0.0 si no hay reseñas)
    val autor: String,
    val cantidadPaginas: Int,
    val isbn13: String,
    val idioma: String,
    val editorial: String,
    val fechaPublicacion: String,
    val estado: String,
    val duenioId: Int?,
    val duenioNombre: String,
    val bibliokarma: Int
)