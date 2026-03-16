package ar.edu.unsam.phm.controller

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

@RestController
@RequestMapping("/v1/auth")
@CrossOrigin(origins = [
    "http://localhost:5173",
    "http://localhost:5174"
])
class AuthController(val authService: AuthService) {
    @PostMapping("/login")
    fun login(): String {
        return "Login"
    }

    @PostMapping("/register")
    fun register(@RequestBody userDto: RegisterUserDTO): ResponseEntity<String> {
        try {
            authService.register(userDto)
        }
        catch (e: UserConflictError) {
            return ResponseEntity.badRequest().body(e.message)
        }

        return ResponseEntity.ok("Hash de login??")
        //return "Register: nombre: ${userDto.nombre}, email: ${userDto.email}, password: ${userDto.password}"
    }
}

