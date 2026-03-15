package ar.edu.unsam.phm.controller

import ar.edu.unsam.phm.dto.UsuarioDTO
import ar.edu.unsam.phm.dto.UsuarioEstadisticasDTO
import ar.edu.unsam.phm.mapper.UsuarioMapper
import ar.edu.unsam.phm.service.UsuarioService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*


@RestController
@RequestMapping("/v1/users")
@CrossOrigin(origins = [
    "http://localhost:5173"
])
class UsuarioController( private val usuarioService: UsuarioService) {

    @GetMapping()
    fun getUsuarios(): ResponseEntity<List<UsuarioDTO>> {
        val usuarios = usuarioService.getUsuarios()
        return ResponseEntity.ok(usuarios.map{ UsuarioMapper.toDTO(it) })
    }

    @GetMapping("/{id}")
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

    @GetMapping("/{id}/estadisticas")
    fun getEstadisticasUsuario(@PathVariable id: Int): ResponseEntity<UsuarioEstadisticasDTO> {
        return ResponseEntity.ok(usuarioService.getEstadisticasUsuario(id))
    }

}