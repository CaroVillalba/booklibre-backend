package ar.edu.unsam.phm.mapper

import ar.edu.unsam.phm.domain.Usuario
import ar.edu.unsam.phm.dto.PerfilUsuarioDTO
import ar.edu.unsam.phm.dto.UsuarioActualizacionDTO
import ar.edu.unsam.phm.dto.UsuarioDTO

object UsuarioMapper {

    fun toDTO(usuario: Usuario): UsuarioDTO {
        return UsuarioDTO(
            id = usuario.id,
            nombre = usuario.nombre,
            descripcion = usuario.descripcion,
            email = usuario.email,
            celular = usuario.celular,
            ciudad = usuario.ciudad,
            tipoUsuario = usuario.tipoUsuario,
            biblioKarmas = usuario.biblioKarmas,
            fotoPerfil = usuario.fotoPerfil,
            fechaRegistro = usuario.fechaRegistro,
        )
    }

    fun toPerfilUsuarioDTO(usuario: Usuario, librosLeidos : Int, librosPrestados : Int): PerfilUsuarioDTO {
        return PerfilUsuarioDTO(
            id = usuario.id,
            nombre = usuario.nombre,
            descripcion = usuario.descripcion,
            email = usuario.email,
            celular = usuario.celular,
            ciudad = usuario.ciudad,
            tipoUsuario = usuario.tipoUsuario,
            biblioKarmas = usuario.biblioKarmas,
            fotoPerfil = usuario.fotoPerfil,
            fechaRegistro = usuario.fechaRegistro,
            librosPrestados = librosPrestados,
            librosLeidos = librosLeidos
        )
    }

    fun toEntity(dto: UsuarioDTO): Usuario {
        validate(dto)
        return Usuario(
            nombre = dto.nombre,
            descripcion = dto.descripcion,
            email = dto.email,
            celular = dto.celular,
            ciudad = dto.ciudad,
            tipoUsuario = dto.tipoUsuario,
            biblioKarmas = dto.biblioKarmas,
            fotoPerfil = dto.fotoPerfil,
            fechaRegistro = dto.fechaRegistro,
        )
    }

    fun toUpdateEntity(usuario: Usuario, dto: UsuarioActualizacionDTO): Usuario {
        validarActualizacion(dto)
        usuario.descripcion = dto.descripcion
        usuario.email = dto.email
        usuario.celular = dto.celular
        usuario.ciudad = dto.ciudad
        usuario.tipoUsuario = dto.tipoUsuario
        usuario.fotoPerfil = dto.fotoPerfil
        return usuario
    }

    private fun validate(dto: UsuarioDTO) {
        if (dto.nombre.isBlank()) throw IllegalArgumentException("El nombre no puede estar vacío")
        if (dto.email.isBlank()) throw IllegalArgumentException("El email no puede estar vacío")
        if (dto.celular.isBlank()) throw IllegalArgumentException("El celular no puede estar vacío")
        if (dto.ciudad.isBlank()) throw IllegalArgumentException("La ciudad no puede estar vacía")
    }

    private fun validarActualizacion(dto: UsuarioActualizacionDTO) {
        if (dto.email.isBlank()) throw IllegalArgumentException("El email no puede quedar vacio")
        if (dto.celular.isBlank()) throw IllegalArgumentException("El celular no puede quedar vacio")
        if (dto.ciudad.isBlank()) throw IllegalArgumentException("La ciudad no puede quedar vacia")
    }
}