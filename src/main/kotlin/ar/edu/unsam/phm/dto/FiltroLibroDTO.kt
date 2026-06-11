package ar.edu.unsam.phm.dto

import ar.edu.unsam.phm.domain.Genero
import com.fasterxml.jackson.core.JsonParser
import com.fasterxml.jackson.databind.DeserializationContext
import com.fasterxml.jackson.databind.JsonDeserializer
import com.fasterxml.jackson.databind.annotation.JsonDeserialize
import java.time.LocalDate

data class FiltroLibroDTO(
    val titulo: String? = null,
    @JsonDeserialize(contentUsing = GeneroDeserializer::class)
    val generos: List<Genero>? = null,
    val paginasMin: Int? = null,
    val paginasMax: Int? = null,
    val isbn: String? = null,
    val desde: LocalDate,
    val hasta: LocalDate,
    val prestadoPorUsuario: String? = null,
    val page: Int = 0,
    val size: Int = 10,
    val sortBy: String = "titulo", // titulo, autor, duenioNombre, rating
    val direction: String = "asc" // asc o desc
)

class GeneroDeserializer : JsonDeserializer<Genero>() {
    override fun deserialize(p: JsonParser, ctxt: DeserializationContext): Genero {
        return Genero.valueOf(p.text.uppercase())
    }
}