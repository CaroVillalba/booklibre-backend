package ar.edu.unsam.phm.security

import ar.edu.unsam.phm.exception.InvalidCredentialsException
import org.springframework.security.core.context.SecurityContextHolder

object SecurityUtils {

    fun getCurrentUserPrincipal(): UserPrincipal {
        val authentication = SecurityContextHolder.getContext().authentication
            ?: throw InvalidCredentialsException("No hay usuario autenticado")

        val principal = authentication.principal

        return when (principal) {
            is UserPrincipal -> principal
            else -> throw InvalidCredentialsException("Usuario Principal inválido en el contexto de seguridad")
        }
    }

    fun getCurrentUserId(): Long = getCurrentUserPrincipal().id

    fun getCurrentUserEmail(): String = getCurrentUserPrincipal().email

    fun getCurrentUserRoles(): String = getCurrentUserPrincipal().roles
}