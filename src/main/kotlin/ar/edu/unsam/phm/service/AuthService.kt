package ar.edu.unsam.phm.service

import ar.edu.unsam.phm.domain.TipoUsuario
import ar.edu.unsam.phm.domain.Usuario
import ar.edu.unsam.phm.domain.UsuarioRepository
import ar.edu.unsam.phm.dto.LoginUserDTO
import ar.edu.unsam.phm.dto.RegisterUserDTO
import ar.edu.unsam.phm.exception.*
import org.springframework.stereotype.Service

import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

data class Session(val userId: Int?)

@Service
class AuthService (private val usuarioRepository: UsuarioRepository) {
    fun register(userDto: RegisterUserDTO) {
        var userConflicts = ""

        //Verifica si los datos son null o whitespace
        if (userDto.email.isNullOrBlank() || userDto.password.isNullOrBlank() || userDto.nombre.isNullOrBlank())
            throw MissingCredentialsException("Faltan datos en la request, o los datos estan vacios.")

        //Verifica si ya hay un usuario
        if (usuarioRepository.findByNombre(userDto.nombre) != null)
            throw UserConflictError("Ya existe un usuario con las credenciales ingresadas")

        if (usuarioRepository.findByEmail(userDto.email) != null)
            throw UserConflictError("Ya existe un usuario con las credenciales ingresadas")

        usuarioRepository.save(
            Usuario(
            userDto.nombre,
            "",
            userDto.email,
            "12345",
            "",
            TipoUsuario.LECTOR_PUBLICADOR,
            0,
            null,
            password = userDto.password)
        )
    }

    fun login(userDto: LoginUserDTO): String {
        var usuario = usuarioRepository.findByEmail(userDto.email)

        if (userDto.email.isNullOrBlank() || userDto.password.isNullOrBlank()) {
            throw MissingCredentialsException("Falta o el email o la contraseña.")
        }

        //Valida que el usuario exista
        if (usuario == null) {
            throw UserNotFoundException("El correo electronico o la contraseña son incorrectos.")
        }

        //Valida la password
        if (usuario.password != userDto.password) {
            throw PasswordDoesntMatchException("El correo electronico o la contraseña son incorrectos.")
        }

        return usuario.id.toString()
    }
}
