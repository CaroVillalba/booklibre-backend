/* package ar.edu.unsam.phm.controller

import ar.edu.unsam.phm.dto.RegisterUserDTO
import ar.edu.unsam.phm.service.AuthService
import org.springframework.web.bind.annotation.CrossOrigin
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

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
    fun register(@RequestBody userDto: RegisterUserDTO): String {
        authService.register(userDto)
        return "Register: nombre: ${userDto.nombre}, email: ${userDto.email}, password: ${userDto.password}"
    }
}

 */