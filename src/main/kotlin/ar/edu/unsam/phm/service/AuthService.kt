package ar.edu.unsam.phm.service

import ar.edu.unsam.phm.domain.RefreshToken
import ar.edu.unsam.phm.domain.TipoUsuario
//import ar.edu.unsam.phm.domain.UserAnalytics
import ar.edu.unsam.phm.domain.Usuario
import ar.edu.unsam.phm.dto.LoginUserDTO
import ar.edu.unsam.phm.dto.RegisterUserDTO
import ar.edu.unsam.phm.dto.TokenResponseDTO
import ar.edu.unsam.phm.exception.*
//import ar.edu.unsam.phm.repository.AnalyticsRepository
import ar.edu.unsam.phm.repository.RefreshTokenRepository
import ar.edu.unsam.phm.repository.UsuarioRepository
import ar.edu.unsam.phm.security.TokenUtils
import jakarta.transaction.Transactional
import org.antlr.v4.runtime.Token
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.stereotype.Service
import java.time.LocalDateTime

@Transactional
@Service
class AuthService : UserDetailsService {

    @Autowired
    private lateinit var usuarioRepository: UsuarioRepository

    @Autowired
    private lateinit var tokenUtils: TokenUtils

    @Autowired
    private lateinit var refreshTokenRepository: RefreshTokenRepository

    //@Autowired
    //private lateinit var analyticsRepository: AnalyticsRepository


    fun register(userDto: RegisterUserDTO) {
        if (userDto.email.isBlank() || userDto.password.isBlank() || userDto.nombre.isBlank())
            throw InvalidCredentialsException("Ninguna de las credenciales pueden ser vacias.")

        if (usuarioRepository.searchByExactUsername(userDto.nombre) != null)
            throw UserConflictError("Hubieron conflictos con usuarios existentes")

        if (usuarioRepository.searchByExactEmail(userDto.email) != null)
            throw UserConflictError("Hubieron conflictos con usuarios existentes")

        val usuario = Usuario(
            userDto.nombre,
            "",
            email = userDto.email,
            "",
            "",
            userDto.tipoUsuario,
            fotoPerfil = null,
            password = userDto.password
        )

        usuarioRepository.save(usuario)
        //analyticsRepository.save(UserAnalytics(usuario.id!!))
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

        return issueToken(userDto.email, usuario.id!!, usuario.tipoUsuario.toString())
    }

    //Crea un token de acceso + un refresh token
    @Transactional
    fun issueToken(username: String, id: Long, roles: String): TokenResponseDTO {
        val accessToken = tokenUtils.createToken(username, id, roles)
            ?: throw InvalidCredentialsException("Error generando access token")
        val refreshToken = createRefreshToken(username)
        return TokenResponseDTO(accessToken, refreshToken)
    }

    //Cuando el acceso expira, usa el refreshToken para obtener un nuevo token de acceso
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
        return issueToken(refreshToken.username, usuario.id!!, usuario.tipoUsuario.toString())
    }

    // Crea un refresh token segun email
    private fun createRefreshToken(username: String): String {
        val tokenString = tokenUtils.generateRefreshToken()
        val expirationDays = tokenUtils.getRefreshTokenExpirationDays()

        //NO BORRAR ES PARA PRUEBAS:
        // val expirationMinutes = tokenUtils.getRefreshTokenExpirationMinutes()

        val refreshToken = RefreshToken().apply {
            tokenHash = tokenUtils.hashToken(tokenString)
            this.username = username
            expirationDate = LocalDateTime.now().plusDays(expirationDays.toLong())

            //NO BORRAR ES PARA PRUEBAS:
            //expirationDate = LocalDateTime.now().plusMinutes(expirationMinutes.toLong())
        }

        refreshTokenRepository.save(refreshToken)
        return tokenString
    }

    override fun loadUserByUsername(username: String?): UserDetails {
        if (username == null) throw InvalidCredentialsException("Las credenciales no pueden estar vacias!")
        val user = validarUsuario(username)
        return user.buildUser()
    }
}
