package ar.edu.unsam.phm.service

import ar.edu.unsam.phm.domain.TipoUsuario
import ar.edu.unsam.phm.domain.Usuario
import ar.edu.unsam.phm.dto.LoginUserDTO
import ar.edu.unsam.phm.dto.RegisterUserDTO
import ar.edu.unsam.phm.exception.*
import ar.edu.unsam.phm.repository.UsuarioRepository
import org.springframework.stereotype.Service

import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

data class Session(val userId: Int?)

@Service
class AuthService (private val usuarioRepository: UsuarioRepository) {
    fun register(userDto: RegisterUserDTO) {
        if (usuarioRepository.searchByExactUsername(userDto.nombre) != null)
            throw UserConflictError("Hubieron conflictos con usuarios existentes")

        if (usuarioRepository.searchByExactEmail(userDto.email) != null)
            throw UserConflictError("Hubieron conflictos con usuarios existentes")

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
        var usuario = usuarioRepository.searchByExactEmail(userDto.email)

        if (userDto.email == "" || userDto.password == "")
            throw MissingCredentialsException("Falta o el email o la contraseña.")


        //Valida que el usuario exista
        if (usuario == null)
            throw UserNotFoundException("El correo electronico o la contraseña son incorrectos.")


        //Valida la password
        if (usuario.password != userDto.password) {
            throw PasswordDoesntMatchException("El correo electronico o la contraseña son incorrectos.")
        }

        return usuario.id.toString()
    }
}
