package ar.edu.unsam.phm.controller

import ar.edu.unsam.phm.domain.Usuario
import ar.edu.unsam.phm.dto.LoginUserDTO
import ar.edu.unsam.phm.dto.RefreshTokenRequestDTO
import ar.edu.unsam.phm.dto.RegisterUserDTO
import ar.edu.unsam.phm.dto.TokenResponseDTO
import ar.edu.unsam.phm.exception.*
import ar.edu.unsam.phm.exception.UserConflictError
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
            return ResponseEntity.badRequest().body(e.message)
        }

        return ResponseEntity.ok("")
    }


    @PostMapping("/login")
    fun login(loginUserDTO: LoginUserDTO): TokenResponseDTO {
        return authService.login(loginUserDTO)
    }

    @PostMapping("/refresh")
    fun refresh(@RequestBody body: RefreshTokenRequestDTO): TokenResponseDTO {
        return authService.refreshAccessToken(body.refreshToken)
    }
}
