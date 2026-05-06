package ar.edu.unsam.phm.mapper

import ar.edu.unsam.phm.domain.*
import ar.edu.unsam.phm.dto.LibroDTO
import ar.edu.unsam.phm.dto.LibroFormDTO
import ar.edu.unsam.phm.exception.TipoLibroDesconocidoException
import ar.edu.unsam.phm.repository.UsuarioRepository

object LibroMapper {
    lateinit var usuarioRepository: UsuarioRepository

    fun toDTO(
        libro: Libro
    ): LibroDTO {
        val duenio = libro.duenioId?.let { usuarioRepository.findById(it).orElse(null) }

        return LibroDTO(
            libro.id.toString(),
            libro.imgUrl,
            libro.titulo,
            libro.tipoToDTO(),
            libro.descripcion,
            libro.genero.name,
            libro.ratingPromedio, // REFACTOR: Usar el rating persistido en lugar de pasarlo como parámetro
            libro.autor,
            libro.cantidadPaginas,
            libro.isbn13,
            libro.idioma.name,
            libro.editorial,
            libro.fechaPublicacion.toString(),
            libro.estado.name,
            libro.duenioId,
            duenio?.nombre ?: "Sin dueño",
            bibliokarma = 0 //Se pueden devolver reservas en vez de libros
        )
    }
    fun toLibroAEditarDTO(libro: Libro): LibroFormDTO {
        return LibroFormDTO(
            libro.id.toString(),
            libro.imgUrl,
            libro.titulo,
            libro.tipoToDTO(),
            libro.genero.name,
            libro.autor,
            libro.idioma.name,
            libro.estado.name,
            libro.editorial,
            libro.fechaPublicacion.toString(),
            libro.cantidadPaginas,
            libro.isbn13,
            libro.descripcion
        )
    }
    private fun Libro.tipoToDTO(): String =
        when (this) {
            is LibroComun -> "COMUN"
            is LibroConDedicatoria -> "DEDICATORIA"
            is LibroColeccionable -> "COLECCIONABLE"
            else -> throw TipoLibroDesconocidoException("El tipo de libro ${this::class.simpleName} no es reconocido")
        }
}