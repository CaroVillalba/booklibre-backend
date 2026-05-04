package ar.edu.unsam.phm.security

import ar.edu.unsam.phm.exception.InvalidCredentialsException
import ar.edu.unsam.phm.exception.TokenExpiredException
import io.jsonwebtoken.ExpiredJwtException
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.stereotype.Component
import java.security.SecureRandom
import java.security.MessageDigest
import java.util.*
import kotlin.time.Duration.Companion.minutes

@Component
class TokenUtils {
    @Value("\${security.secret-key}")
    lateinit var secretKey: String

    @Value("\${security.access-token-minutes}")
    var accessTokenMinutes: Int = 30

    //NO BORRAR ES PARA PRUEBAS:
    /*@Value("\${security.refresh-token-minutes}")
    var refreshTokenMinutes: Int = 10080 // 7 días por defecto*/

    @Value("\${security.refresh-token-days}")
    var refreshTokenDays: Int = 7

    val logger: Logger = LoggerFactory.getLogger(TokenUtils::class.java)

    fun createToken(nombre: String, id: Long, roles: String): String? {
        val longExpirationTime = accessTokenMinutes.minutes.inWholeMilliseconds

        val now = Date()

        return Jwts.builder()
            .subject(nombre)
            .issuedAt(now)
            .expiration(Date(now.time + longExpirationTime))
            .claim("roles", roles)
            .claim("id", id)
            .signWith(Keys.hmacShaKeyFor(secretKey.toByteArray()))
            .compact()
    }

    fun generateRefreshToken(): String {
        val secureRandom = SecureRandom()
        val bytes = ByteArray(32)
        secureRandom.nextBytes(bytes)
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)
    }

    fun getRefreshTokenExpirationDays(): Int = refreshTokenDays

    //NO BORRAR ES PARA PRUEBAS:
    //fun getRefreshTokenExpirationMinutes(): Int = refreshTokenMinutes

    fun hashToken(token: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hash = digest.digest((token + secretKey).toByteArray())
        return Base64.getEncoder().encodeToString(hash)
    }

    fun getAuthentication(token: String): UsernamePasswordAuthenticationToken {
        try {
            val secret = Keys.hmacShaKeyFor(secretKey.toByteArray())
            val claims = Jwts.parser()
                .verifyWith(secret)
                .build()
                // acá se valida el vencimiento del token
                .parseSignedClaims(token)
                .payload

            // Token no tiene usuario
            if (claims.subject == null || claims.subject.isBlank()) {
                throw InvalidCredentialsException("Las credenciales ingresadas son invalidas")
            }

            logger.info("Token decoded, user: " + claims.subject + " - roles: " + claims["roles"])

            val rol = SimpleGrantedAuthority(claims["roles"] as String)
            val userId = claims["id"] as Int


            val principal = UserPrincipal(
                email = claims.subject,
                id = userId.toLong(),
                roles = claims["roles"] as String
            )

            return UsernamePasswordAuthenticationToken(principal, null, listOf(rol))

        } catch (expiredJwtException: ExpiredJwtException) {
            throw TokenExpiredException("Sesión vencida")
        }
    }
}