package ar.edu.unsam.phm.controller

import ar.edu.unsam.phm.dto.ComentarioDTO
import ar.edu.unsam.phm.mapper.ComentarioMapper
import ar.edu.unsam.phm.service.ComentarioService
import ar.edu.unsam.phm.service.LibroService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.CrossOrigin
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/v1/comments")
@CrossOrigin(origins = [
    "http://localhost:5173",
    "http://localhost:5174"
])
class ComentarioController (val comentarioService: ComentarioService, val libroService: LibroService) {

    @GetMapping("libro/{libro}")
    fun obtenerComentariosLibro(@PathVariable libro: Int): ResponseEntity<List<ComentarioDTO>> {
        //Ya pero POR QUE RETORNA UN PAIR LOL
        var libro = libroService.obtenerPorId(libro).component1()
        var comentarios = comentarioService.obtenerComentariosLibro(libro)
        return ResponseEntity.status(200).body(ComentarioMapper.listToDTO(comentarios))
    }
}