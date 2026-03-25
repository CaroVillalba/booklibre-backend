
package ar.edu.unsam.phm.controller

import ar.edu.unsam.phm.domain.Usuario
import ar.edu.unsam.phm.dto.LoginUserDTO
import ar.edu.unsam.phm.dto.RegisterUserDTO
import ar.edu.unsam.phm.exception.*
import ar.edu.unsam.phm.service.AuthService
import jakarta.servlet.http.Cookie
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.http.HttpHeaders
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/v1/auth")
@CrossOrigin(origins = [
    "http://localhost:5173",
    "http://localhost:5174"
])
class AuthController(val authService: AuthService) {

    @PostMapping("/register")
    fun register(@RequestBody userDto: RegisterUserDTO): ResponseEntity<String> {
        try {
            authService.register(userDto)
        }
        catch (e: UserConflictError) {
            return ResponseEntity.badRequest().body(e.errors)
        }

        return ResponseEntity.ok("Hash de login??")
    }


    @GetMapping("/login")
    fun login(
        @RequestParam email: String,
        @RequestParam pw: String,
        @RequestParam rememberMe: Boolean
    ): ResponseEntity<String> {
        val userId: String

        try {
            userId = authService.login(LoginUserDTO(email, pw, rememberMe))
        }
        catch (e: UserNotFoundException) {
            return ResponseEntity.status(404).body(e.message)
        }
        catch (e: PasswordDoesntMatchException) {
            return ResponseEntity.status(401).body(e.message)
        }

        return ResponseEntity.ok(userId)
    }
}