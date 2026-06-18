package ar.edu.unsam.phm.mapper

import ar.edu.unsam.phm.domain.*
import ar.edu.unsam.phm.dto.LibroDTO
import ar.edu.unsam.phm.dto.LibroDetalleDTO
import ar.edu.unsam.phm.dto.LibroFormDTO
import ar.edu.unsam.phm.exception.TipoLibroDesconocidoException
import ar.edu.unsam.phm.repository.UsuarioRepository
import ar.edu.unsam.phm.repository.projections.LibroConClicksProjection

object LibroMapper {
    lateinit var usuarioRepository: UsuarioRepository

    fun toDTO(
        libro: Libro
    ): LibroDTO {
        return LibroDTO(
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
            libro.duenioNombre ?: "Desconocido"
        ).apply {
            id = libro.id!!.toHexString()
        }
    }

    fun toDTO(libro: LibroConClicksProjection): LibroDTO {
        return LibroDTO(
            libro.imgUrl,
            libro.titulo,
            libro.tipo,
            libro.descripcion,
            libro.genero,
            libro.rating,
            libro.autor,
            libro.cantidadPaginas,
            libro.isbn13,
            libro.idioma,
            libro.editorial,
            libro.fechaPublicacion,
            libro.estado,
            libro.duenioNombre
        ).apply {
            id = libro.id.toHexString()
        }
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
            libro.id!!.toHexString(),
            libro.imgUrl,
            libro.titulo,
            libro.titulo,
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
            libro.duenioNombre ?: "Desconocido",
            0,
            libro.resenias,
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