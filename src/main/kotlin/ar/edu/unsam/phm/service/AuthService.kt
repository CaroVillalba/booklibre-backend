package ar.edu.unsam.phm.service

import ar.edu.unsam.phm.domain.RefreshToken
import ar.edu.unsam.phm.domain.TipoUsuario
import ar.edu.unsam.phm.domain.Usuario
import ar.edu.unsam.phm.dto.LoginUserDTO
import ar.edu.unsam.phm.dto.RegisterUserDTO
import ar.edu.unsam.phm.dto.TokenResponseDTO
import ar.edu.unsam.phm.exception.*
import ar.edu.unsam.phm.repository.RefreshTokenRepository
import ar.edu.unsam.phm.repository.UsuarioRepository
import ar.edu.unsam.phm.security.TokenUtils
import jakarta.transaction.Transactional
import org.antlr.v4.runtime.Token
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Service
import java.time.LocalDateTime

data class Session(val userId: Int?)

@Service
class AuthService {

    @Autowired
    private lateinit var usuarioRepository: UsuarioRepository

    @Autowired
    private lateinit var tokenUtils: TokenUtils

    @Autowired
    private lateinit var refreshTokenRepository: RefreshTokenRepository


    fun register(userDto: RegisterUserDTO) {
        if (userDto.email.isBlank() || userDto.password.isBlank() || userDto.nombre.isBlank())
            throw InvalidCredentialsException("Ninguna de las credenciales pueden ser vacias.")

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

    fun validarUsuario(userDtoEmail: String): Usuario {
        //Credenciales validas?
        if (userDtoEmail.isBlank())
            throw MissingCredentialsException("Falta o el email o la contraseña.")

        var usuario = usuarioRepository.searchByExactEmail(userDtoEmail)

        //Valida que el usuario exista

        if (usuario == null)
            throw UserNotFoundException("El correo electrónico o la contraseña son incorrectos.")

        return usuario
    }

    @Transactional(Transactional.TxType.NEVER)
    fun login(userDto: LoginUserDTO): TokenResponseDTO {
        val usuario = validarUsuario(userDto.email)

        usuario.validarCredenciales(userDto.password)

        //return usuario.id.toString()
        return issueToken(userDto.email, usuario.roles.map {it.name})
    }

    @Transactional
    fun issueToken(username: String, roles: List<String>): TokenResponseDTO {
        val accessToken = tokenUtils.createToken(username, roles)
            ?: throw InvalidCredentialsException("Error generando access token")
        val refreshToken = createRefreshToken(username)
        return TokenResponseDTO(accessToken, refreshToken)
    }

    @Transactional
    fun refreshAccessToken(refreshTokenString: String): TokenResponseDTO {
        val tokenHash = tokenUtils.hashToken(refreshTokenString)
        val refreshToken = refreshTokenRepository.findByTokenHash(tokenHash)
            .orElseThrow { InvalidCredentialsException("Refresh token no encontrado") }

        if (!refreshToken.isValid()) {
            throw InvalidCredentialsException("Refresh token expirado o revocado")
        }

        // Revocamos el refresh token viejo por seguridad
        refreshToken.revoked = true
        refreshTokenRepository.save(refreshToken)

        // Generamos el nuevo refresh token
        val usuario = validarUsuario(refreshToken.username)
        return issueToken(refreshToken.username, usuario.roles.map { it.name })
    }

    private fun createRefreshToken(username: String): String {
        val tokenString = tokenUtils.generateRefreshToken()
        val expirationDays = tokenUtils.getRefreshTokenExpirationDays()

        val refreshToken = RefreshToken().apply {
            tokenHash = tokenUtils.hashToken(tokenString)
            this.username = username
            expirationDate = LocalDateTime.now().plusDays(expirationDays.toLong())
        }

        refreshTokenRepository.save(refreshToken)
        return tokenString
    }
}
