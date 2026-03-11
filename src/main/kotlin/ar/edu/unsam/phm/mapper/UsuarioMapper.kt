package ar.edu.unsam.phm.mapper

import ar.edu.unsam.phm.domain.Usuario
import ar.edu.unsam.phm.dto.UsuarioDTO


object UsuarioMapper{
    fun toDTO(usuario : Usuario) : UsuarioDTO{
    return UsuarioDTO(
        id = usuario.id,
        nombre = usuario.nombre,
        descripcion = usuario.descripcion,
        email = usuario.email,
        celular = usuario.celular,
        ciudad = usuario.ciudad,
        tipoUsuario = usuario.tipoUsuario,
        reservas = usuario.reservas,
        biblioKarmas = usuario.biblioKarmas
    )
}
    fun toEntity(dto: UsuarioDTO): Usuario {
        validate(dto)
        return Usuario(
            nombre = dto.nombre ,
            descripcion = dto.descripcion ,
            email = dto.email ,
            celular = dto.celular ,
            ciudad = dto.ciudad ,
            tipoUsuario = dto.tipoUsuario ,
            reservas = dto.reservas,
            biblioKarmas = dto.biblioKarmas
        )
    }

    fun toUpdateEntity(usuario: Usuario, dto: UsuarioDTO ): Usuario {
        validate(dto)
        usuario.descripcion = dto.descripcion
        usuario.email = dto.email
        usuario.celular = dto.celular
        usuario.ciudad = dto.ciudad
        usuario.tipoUsuario = dto.tipoUsuario
        usuario.reservas = dto.reservas
        usuario.biblioKarmas = dto.biblioKarmas
        return usuario
    }

    private fun validate(dto: UsuarioDTO){
        if(dto.nombre.isBlank()) throw IllegalArgumentException("El nombre no puede estar vacío")
        if(dto.email.isBlank()) throw IllegalArgumentException("El email no puede estar vacío")
        if(dto.celular <= 0) throw IllegalArgumentException("El celular debe ser un número positivo")
        if(dto.ciudad.isBlank()) throw IllegalArgumentException("La ciudad no puede estar vacía")

    }

}