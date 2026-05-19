package ar.edu.unsam.phm.mapper

import ar.edu.unsam.phm.domain.*
import ar.edu.unsam.phm.dto.LibroDTO
import ar.edu.unsam.phm.dto.LibroDetalleDTO
import ar.edu.unsam.phm.dto.LibroFormDTO
import ar.edu.unsam.phm.exception.TipoLibroDesconocidoException
import ar.edu.unsam.phm.repository.UsuarioRepository

object LibroMapper {
    lateinit var usuarioRepository: UsuarioRepository

    fun toDTO(
        libro: Libro
    ): LibroDTO {
        return LibroDTO(
            libro.id!!.toHexString(),
            libro.imgUrl,
            libro.titulo,
            libro.tipoToDTO(),
            libro.descripcion,
            libro.genero.name,
            libro.ratingPromedio,
            libro.autor,
            libro.cantidadPaginas,
            libro.isbn13,
            libro.idioma.name,
            libro.editorial,
            libro.fechaPublicacion,
            libro.estado.name,
            libro.duenioId,
            duenioNombre = libro.duenioNombre ?: "Desconocido",
            bibliokarma = 0
        )
    }

    fun toLibroAEditarDTO(libro: Libro): LibroFormDTO {
        return LibroFormDTO(
            libro.id!!.toHexString(),
            libro.imgUrl,
            libro.titulo,
            libro.tipoToDTO(),
            libro.genero.name,
            libro.autor,
            libro.idioma.name,
            libro.estado.name,
            libro.editorial,
            libro.fechaPublicacion,
            libro.cantidadPaginas,
            libro.isbn13,
            libro.descripcion
        )
    }

    fun toDetalleDTO(libro: Libro): LibroDetalleDTO {
        return LibroDetalleDTO(
            id = libro.id!!.toHexString(),
            imgUrl = libro.imgUrl,
            titulo = libro.titulo,
            tipo = libro.titulo,
            descripcion = libro.descripcion,
            genero = libro.genero.name,
            rating = libro.ratingPromedio,
            autor = libro.autor,
            cantidadPaginas = libro.cantidadPaginas,
            isbn13 = libro.isbn13,
            idioma = libro.idioma.name,
            editorial = libro.editorial,
            fechaPublicacion = libro.fechaPublicacion,
            estado = libro.estado.name,
            duenioId = libro.duenioId,
            duenioNombre = libro.duenioNombre ?: "Desconocido",
            bibliokarma = 0,
            resenias = libro.resenias,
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