package ar.edu.unsam.phm.service

import ar.edu.unsam.phm.domain.TipoUsuario
import ar.edu.unsam.phm.domain.Usuario
import ar.edu.unsam.phm.dto.LoginUserDTO
import ar.edu.unsam.phm.dto.RegisterUserDTO
import ar.edu.unsam.phm.exception.*
import ar.edu.unsam.phm.repository.UsuarioRepository
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service

@Service
class AuthService (
        private val usuarioRepository: UsuarioRepository,
        private val passwordEncoder: PasswordEncoder
    ) {
    fun register(userDto: RegisterUserDTO) {
        if (usuarioRepository.searchByExactUsername(userDto.nombre) != null)
            throw UserConflictError("Hubieron conflictos con usuarios existentes")

        if (usuarioRepository.searchByExactEmail(userDto.email) != null)
            throw UserConflictError("Hubieron conflictos con usuarios existentes")

        usuarioRepository.save(
            Usuario(
                userDto.nombre,
                "",
                email = userDto.email,
                "",
                "",
                TipoUsuario.LECTOR_PUBLICADOR,
                fotoPerfil = null,
                password = passwordEncoder.encode(userDto.password)
            )
        )
    }

    fun login(userDto: LoginUserDTO): String {
        val usuario = usuarioRepository.searchByExactEmail(userDto.email)

        if (userDto.email == "" || userDto.password == "")
            throw MissingCredentialsException("Falta o el email o la contraseña.")

        if (usuario == null)
            throw UserNotFoundException("El correo electrónico o la contraseña son incorrectos.")

        if (!passwordEncoder.matches(userDto.password, usuario.password)) {
            throw PasswordDoesntMatchException("El correo electrónico o la contraseña son incorrectos.")
        }

        return usuario.id.toString()
    }
}
