package ar.edu.unsam.phm.controller

import ar.edu.unsam.phm.dto.UsuarioDTO
import ar.edu.unsam.phm.mapper.UsuarioMapper
import ar.edu.unsam.phm.service.UsuarioService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*


@RestController
@RequestMapping("/v1/local")
@CrossOrigin(origins = [
    "http://localhost:5173",
    "http://localhost:5174"
])
class UsuarioController( private val usuarioService: UsuarioService) {

    @GetMapping("/usuarios/{id}")
    fun getUsuarioPorId(@PathVariable id: Int): ResponseEntity<UsuarioDTO> {
        val usuario = usuarioService.getUsuarioPorId(id)
        return ResponseEntity.ok(UsuarioMapper.toDTO(usuario))
    }

    @PatchMapping
    fun actualizarUsuario(@RequestBody dto: UsuarioDTO) {
        val usuarioExistente = usuarioService.getUsuarioPorId(dto.id?: throw IllegalArgumentException("ID de usuario es requerido"))
        val usuarioActualizado = UsuarioMapper.toUpdateEntity(usuarioExistente, dto)
        usuarioService.actualizarUsuario(usuarioActualizado)
    }

}