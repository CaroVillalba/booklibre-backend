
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


    @PostMapping("/login")
    fun login(@RequestBody userDto: LoginUserDTO, response: HttpServletResponse): ResponseEntity<String> {
        var sessionId: String
        try {
            sessionId = authService.login(userDto)
        }
        catch (e: UserNotFoundException) {
            return ResponseEntity.status(404).body(e.message)
        }
        catch (e: PasswordDoesntMatchException) {
            return ResponseEntity.status(401).body(e.message)
        }

        val cookie = Cookie("SESSION_ID", sessionId)
        cookie.isHttpOnly = true
        cookie.path = "/"
        cookie.maxAge = 60 * 60 // 1 hour

        response.addCookie(cookie)

        return ResponseEntity.ok().body("Logged in")

    }

    @GetMapping("/me")
    fun getMe(request: HttpServletRequest): ResponseEntity<String> {
        val sessionId = request.cookies?.find{it.name == "SESSION_ID"}?.value ?: return ResponseEntity.status(401).body("Not logged in")

        val usuario: Usuario? = authService.getUserBySessionId(sessionId)

        if (usuario == null)
            return ResponseEntity.status(404).body("Invalid session")

        return ResponseEntity.ok().body(
            usuario.id.toString()
            )

    }
}