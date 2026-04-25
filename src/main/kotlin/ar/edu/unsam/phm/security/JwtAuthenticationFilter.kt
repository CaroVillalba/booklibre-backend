package ar.edu.unsam.phm.security

import ar.edu.unsam.phm.exception.InvalidCredentialsException
import ar.edu.unsam.phm.exception.TokenExpiredException
import ar.edu.unsam.phm.service.UsuarioService
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter
import org.springframework.beans.factory.annotation.Autowired


// Este filtro es para implementar los dos tipos de 401
// 401 vacio -> Credenciales Invalidas
// 401 con header WWW-Authenticate -> Token Expirado

//TODO: Fijarse el nombre
@Component
class JWTAuthorizationFilter : OncePerRequestFilter() {

    @Autowired lateinit var tokenUtils: TokenUtils
    @Autowired lateinit var usuarioService: UsuarioService

    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain
    ) {
        try {
            val bearerToken = request.getHeader("Authorization")
            if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
                val token = bearerToken.substringAfter("Bearer ")
                val usernamePAT = tokenUtils.getAuthentication(token)
                usuarioService.getUsuarioPorEmail(usernamePAT.name) ?: throw InvalidCredentialsException("Credenciales invalidas")
                SecurityContextHolder.getContext().authentication = usernamePAT
                logger.info("username PAT: $usernamePAT")
            }
            filterChain.doFilter(request, response)
        } catch (e: TokenExpiredException) {
            // Captura la excepción de token expirado y devuelve el status code adecuado (401-Unauthorized)
            logger.warn(e.message)
            response.status = HttpServletResponse.SC_UNAUTHORIZED
            response.setHeader("WWW-Authenticate", "Bearer error=\"invalid_token\", error_description=\"The access token expired\"")
            response.contentType = "application/json"
            response.writer.write("{\"error\":\"Token expired\",\"message\":\"${e.message}\"}")

            // Importante: NO llamar a filterChain.doFilter() después de manejar el error
            return
        }
    }
}
