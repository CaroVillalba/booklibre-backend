package ar.edu.unsam.phm.security

import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter

@Component
class JwtAuthenticationFilter(private val jwtUtils: JwtUtils) : OncePerRequestFilter() {
    override fun doFilterInternal(request: HttpServletRequest, response: HttpServletResponse, filterChain: FilterChain) {
        val header = request.getHeader("Authorization")

        if (header != null && header.startsWith("Bearer ")) {
            val token = header.substring(7)
            try {
                val claims = jwtUtils.validateToken(token)
                val email = claims.subject
                val role = claims["role"] as String

                // Spring Security requiere el prefijo ROLE_ para entender que es un permiso oficial
                val authority = SimpleGrantedAuthority("ROLE_$role")

                val auth = UsernamePasswordAuthenticationToken(email, null, listOf(authority))

                // Seteamos la autenticación en el contexto para que esté disponible en toda la request
                SecurityContextHolder.getContext().authentication = auth
            } catch (e: Exception) {
                // Si el token falla, el contexto queda vacío y Spring devolverá 401/403 según corresponda
                SecurityContextHolder.clearContext()
            }
        }
        filterChain.doFilter(request, response)
    }
}