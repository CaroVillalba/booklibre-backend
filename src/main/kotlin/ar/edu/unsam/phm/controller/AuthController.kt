package ar.edu.unsam.phm.controller

import ar.edu.unsam.phm.dto.LoginUserDTO
import ar.edu.unsam.phm.dto.RegisterUserDTO
import ar.edu.unsam.phm.exception.UserConflictError
import ar.edu.unsam.phm.service.AuthService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/v1/auth")
@CrossOrigin(origins = [
    "http://localhost:5173"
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
    fun login(
        @RequestBody loginDto: LoginUserDTO
    ): ResponseEntity<String> {
        println(loginDto)
        val userId = authService.login(loginDto)

        return ResponseEntity.ok(userId)
    }
}
