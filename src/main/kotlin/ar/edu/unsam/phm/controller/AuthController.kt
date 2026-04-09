package ar.edu.unsam.phm.controller

import ar.edu.unsam.phm.dto.LoginUserDTO
import ar.edu.unsam.phm.dto.RegisterUserDTO
import ar.edu.unsam.phm.service.AuthService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/v1/auth")
@CrossOrigin(origins = [
    "http://localhost:5173",
    "http://localhost:5174"
])
class AuthController(val authService: AuthService) {
    @PostMapping("/login")
    fun login(
        @RequestBody loginDTO: LoginUserDTO
    ): ResponseEntity<String> {
        val token = authService.login(loginDTO)

        return ResponseEntity.ok(token)
    }

    @PostMapping("/register")
    fun register(@RequestBody userDto: RegisterUserDTO): ResponseEntity<Unit> {
        authService.register(userDto)

        return ResponseEntity(HttpStatus.CREATED)
    }
}
