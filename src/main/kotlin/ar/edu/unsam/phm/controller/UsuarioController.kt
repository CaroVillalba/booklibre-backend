package ar.edu.unsam.phm.controller

import ar.edu.unsam.phm.dto.LibroUsuarioDTO
import ar.edu.unsam.phm.dto.PageDTO
import ar.edu.unsam.phm.dto.PerfilUsuarioDTO
import ar.edu.unsam.phm.dto.UsuarioActualizacionDTO
import ar.edu.unsam.phm.dto.UsuarioDTO
import ar.edu.unsam.phm.mapper.UsuarioMapper
import ar.edu.unsam.phm.service.LibroService
import ar.edu.unsam.phm.service.UsuarioService
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/v1/usuario")
@CrossOrigin(origins = [
    "http://localhost:5173"
])
class UsuarioController() {
    @Autowired lateinit var usuarioService: UsuarioService
    @Autowired lateinit var libroService: LibroService

    @GetMapping()
    fun getUsuarios(): ResponseEntity<List<UsuarioDTO>> {
        val usuarios = usuarioService.getUsuarios()
        return ResponseEntity.ok(usuarios.map{ UsuarioMapper.toDTO(it) })
    }

    @GetMapping("/{id}")
    fun getUsuarioPorId(@PathVariable id: Long): ResponseEntity<PerfilUsuarioDTO> {
        return ResponseEntity.ok(usuarioService.getPerfilUsuario(id))
    }

    @PatchMapping("/{id}")
    fun actualizarUsuario(@PathVariable id: Long, @RequestBody dto: UsuarioActualizacionDTO): ResponseEntity<UsuarioDTO> {
        return ResponseEntity.ok(usuarioService.actualizarUsuario(id,dto))
    }

    /*
    @GetMapping("/{id}/libros")
    fun getLibrosDeDuenioPaginados(
        @PathVariable id: Long,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "3") size: Int,
        @RequestParam(defaultValue = "fechaAgregado") sortBy: String,
        @RequestParam(defaultValue = "desc") direction: String,
        @RequestParam(defaultValue = "TODOS") estado: String
    ): ResponseEntity<PageDTO<LibroUsuarioDTO>> {
        return ResponseEntity.ok(
            libroService.getLibrosDeDuenioPaginados(id, page, size, sortBy, direction, estado)
        )
    }
     */
}