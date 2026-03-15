package ar.edu.unsam.phm.controller

import ar.edu.unsam.phm.domain.Comentario
import ar.edu.unsam.phm.service.ComentarioService
import org.springframework.web.bind.annotation.CrossOrigin
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/v1/local/comments")
@CrossOrigin(origins = [
    "http://localhost:5173",
    "http://localhost:5174"
])
class ComentarioController (val comentarioService: ComentarioService) {
    @GetMapping
    fun obtenerComentarios(): String {
        return "El endpoint funciona!!!!!!!!!!!!!!!!!!!!!!!!!!!matenme"
    }
}