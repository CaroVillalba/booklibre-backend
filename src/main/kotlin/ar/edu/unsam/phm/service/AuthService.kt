
package ar.edu.unsam.phm.service

import ar.edu.unsam.phm.domain.Reserva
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
    val sessions = ConcurrentHashMap<String, Session>()

    fun register(userDto: RegisterUserDTO) {
        var userConflicts = ""

        if (usuarioRepository.searchByExactUsername(userDto.nombre) != null) {
            userConflicts += "USERNAME_ALREADY_EXISTS,"
        }

        if (usuarioRepository.searchByExactEmail(userDto.email) != null) {
            userConflicts += "EMAIL_ALREADY_EXISTS,"
        }

        if (userConflicts != "") {
            throw UserConflictError("Hubieron conflictos con usuarios existentes", userConflicts)
        }

        usuarioRepository.create(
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

        //Valida que el usuario exista
        if (usuario == null) {
            throw UserNotFoundException("No se encontro un usuario con ese email")
        }

        //Valida la password
        if (usuario.password != userDto.password) {
            throw PasswordDoesntMatchException("La password no coincide")
        }

        //Crea el sessionId y lo asigna al user
        val sessionId = UUID.randomUUID().toString()
        sessions[sessionId] = Session(usuario.id)

        return sessionId
    }

    //Obtiene un usuario por su sessionId
    fun getUserBySessionId(sessionId: String): Usuario? {
        if (sessionId in sessions.keys) {
            return usuarioRepository.getById(sessions[sessionId]!!.userId)
        }
        return null
    }
}