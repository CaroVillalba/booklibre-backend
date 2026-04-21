package ar.edu.unsam.phm.service

import ar.edu.unsam.phm.domain.TipoUsuario
import ar.edu.unsam.phm.domain.Usuario
import ar.edu.unsam.phm.dto.LoginUserDTO
import ar.edu.unsam.phm.dto.RegisterUserDTO
import ar.edu.unsam.phm.exception.*
import ar.edu.unsam.phm.repository.UsuarioRepository
import ar.edu.unsam.phm.security.TokenUtils
import jakarta.transaction.Transactional
import org.springframework.stereotype.Service

data class Session(val userId: Int?)

@Service
class AuthService (private val usuarioRepository: UsuarioRepository, private val tokenUtils: TokenUtils) {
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

    fun validarUsuario(userDto: LoginUserDTO): Usuario {
        //Credenciales validas?
        if (userDto.email.isBlank() || userDto.password.isBlank())
            throw MissingCredentialsException("Falta o el email o la contraseña.")

        var usuario = usuarioRepository.searchByExactEmail(userDto.email)

        //Valida que el usuario exista
        if (usuario == null)
            throw UserNotFoundException("El correo electronico o la contraseña son incorrectos.")

        return usuario
    }

    @Transactional(Transactional.TxType.NEVER)
    fun login(userDto: LoginUserDTO): String {
        val usuario = validarUsuario(userDto)

        usuario.validarCredenciales(userDto.password)

        //return usuario.id.toString()
        return tokenUtils.createToken(userDto, usuario.roles.map {it.name})
    }
}
