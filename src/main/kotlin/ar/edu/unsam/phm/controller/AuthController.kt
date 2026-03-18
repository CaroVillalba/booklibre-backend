
package ar.edu.unsam.phm.controller

import ar.edu.unsam.phm.domain.Usuario
import ar.edu.unsam.phm.dto.LoginUserDTO
import ar.edu.unsam.phm.dto.RegisterUserDTO
import ar.edu.unsam.phm.service.AuthService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.CrossOrigin
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import ar.edu.unsam.phm.exception.*
import org.springframework.web.bind.annotation.GetMapping
import jakarta.servlet.http.Cookie
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse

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
        var sessionId: String = authService.login(userDto)

        val cookie = Cookie("SESSION_ID", sessionId)
        cookie.isHttpOnly = true
        cookie.path = "/"
        cookie.maxAge = 60 * 60 // 1 hour

        response.addCookie(cookie)

        return ResponseEntity.ok("Logged in")
    }

    @GetMapping("/me")
    fun getMe(request: HttpServletRequest): ResponseEntity<String> {
        val sessionId = request.cookies?.find{it.name == "SESSION_ID"}?.value ?: return ResponseEntity.status(401).body("Not logged in")

        val usuario: Usuario? = authService.getUserBySessionId(sessionId)

        if (usuario == null)
            return ResponseEntity.status(401).body("Invalid session")

        return ResponseEntity.ok(usuario.id.toString())
    }
}