package ar.edu.unsam.phm.security

import io.jsonwebtoken.Claims
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import org.springframework.stereotype.Component
import java.util.*
import javax.crypto.SecretKey

@Component
class JwtUtils {
    // Genera una clave segura.
    private val secretKey: SecretKey = Keys.hmacShaKeyFor("una_clave_muy_secreta_y_larga_de_al_menos_32_caracteres".toByteArray())
    private val expirationMillis = 3600000

    fun createToken(email: String, role: String, id: Long): String {
        return Jwts.builder()
            .subject(email)
            .claim("role", role) // Payload
            .claim("id", id) // Payload
            .issuedAt(Date())
            .expiration(Date(System.currentTimeMillis() + expirationMillis))
            .signWith(secretKey) // Firma digital para evitar manipulaciones
            .compact() // Convierte todo en texto largo ej: header.payload.signature
    }

    fun validateToken(token: String): Claims {
        // Si el token fue alterado o expiró, esta función lanzará una excepción
        return Jwts.parser()
            .verifyWith(secretKey)
            .build()
            .parseSignedClaims(token)
            .payload
    }
}