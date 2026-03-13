package ar.edu.unsam.phm.service

import ar.edu.unsam.phm.domain.Usuario
import ar.edu.unsam.phm.domain.UsuarioRepository
import ar.edu.unsam.phm.dto.UsuarioDTO
import org.springframework.stereotype.Service
import java.util.*

@Service
class UsuarioService (private val usuarioRepository: UsuarioRepository) {

    fun getUsuarios(): List<Usuario> {
        return usuarioRepository.getAll()
    }

    fun getUsuarioPorId(id: Int): Usuario {
       return usuarioRepository.getById(id) ?: throw NoSuchElementException("Usuario $id no encontrado")
    }

    fun actualizarUsuario(usuario: Usuario) {
        usuarioRepository.update(usuario)
    }

}