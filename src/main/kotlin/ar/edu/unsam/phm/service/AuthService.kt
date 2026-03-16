
package ar.edu.unsam.phm.service

import ar.edu.unsam.phm.domain.Reserva
import ar.edu.unsam.phm.domain.TipoUsuario
import ar.edu.unsam.phm.domain.Usuario
import ar.edu.unsam.phm.domain.UsuarioRepository
import ar.edu.unsam.phm.dto.RegisterUserDTO
import ar.edu.unsam.phm.exception.*
import org.springframework.stereotype.Service

@Service
class AuthService (private val usuarioRepository: UsuarioRepository) {
    fun register(userDto: RegisterUserDTO) {
        if (usuarioRepository.searchByExactUsername(userDto.nombre) != null) {
            throw UsernameAlreadyExistsException("Ya existe un usuario con ese nombre")
        }

        if (usuarioRepository.searchByExactEmail(userDto.email) != null) {
            throw UserEmailAlreadyExistsException("Ya existe un usuario con ese email")
        }

        usuarioRepository.create(Usuario(
            userDto.nombre,
            "",
            userDto.email,
            "12345",
            "",
            TipoUsuario.LECTOR_PUBLICADOR,
            0,
            null))
    }
}

