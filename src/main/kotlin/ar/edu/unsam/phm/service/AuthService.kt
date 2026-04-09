package ar.edu.unsam.phm.service

import ar.edu.unsam.phm.domain.TipoUsuario
import ar.edu.unsam.phm.domain.Usuario
import ar.edu.unsam.phm.domain.UsuarioRepository
import ar.edu.unsam.phm.dto.LoginUserDTO
import ar.edu.unsam.phm.dto.RegisterUserDTO
import ar.edu.unsam.phm.exception.*
/*import ar.edu.unsam.phm.repository.UsuarioRepository*/
import ar.edu.unsam.phm.security.JwtUtils
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service

import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

data class Session(val userId: Long?)

@Service
class AuthService (
    private val usuarioRepository: UsuarioRepository,
    private val passwordEncoder: PasswordEncoder,
    private val jwtUtils: JwtUtils
) {
    fun login(userDto: LoginUserDTO): String {
        val usuario = usuarioRepository.findByEmail(userDto.email)
            ?: throw UserNotFoundException("Credenciales incorrectas")

        // Validar la password hasheada
        if (!passwordEncoder.matches(userDto.password, usuario.password)) {
            throw PasswordDoesntMatchException("Credenciales incorrectas")
        }

        // Crear token
        return jwtUtils.createToken(usuario.email, usuario.tipoUsuario.name, usuario.id!!)
    }

    fun register(userDto: RegisterUserDTO) {
        if (usuarioRepository.existsByEmail(userDto.email)) {
            throw UserConflictError("El email ya está registrado")
        }

        val nuevoUsuario = Usuario(
            nombre = userDto.nombre,
            email = userDto.email,
            // HASHEAR antes de guardar
            password = passwordEncoder.encode(userDto.password),
            tipoUsuario = TipoUsuario.LECTOR, // Por defecto
            descripcion = "", celular = "", ciudad = "", biblioKarmas = 0, fotoPerfil = null
        )
        usuarioRepository.save(nuevoUsuario)
    }
}
