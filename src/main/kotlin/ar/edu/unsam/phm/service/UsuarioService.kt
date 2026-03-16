package ar.edu.unsam.phm.service

import ar.edu.unsam.phm.domain.ReservaRepository
import ar.edu.unsam.phm.domain.Usuario
import ar.edu.unsam.phm.domain.UsuarioRepository
import ar.edu.unsam.phm.dto.UsuarioDTO
import ar.edu.unsam.phm.dto.UsuarioEstadisticasDTO
import org.springframework.stereotype.Service
import java.util.*

@Service
class UsuarioService (private val usuarioRepository: UsuarioRepository, private val reservaRepository: ReservaRepository) {

    fun getUsuarios(): List<Usuario> {
        return usuarioRepository.getAll()
    }

    fun getUsuarioPorId(id: Int): Usuario {
       return usuarioRepository.getById(id) ?: throw NoSuchElementException("Usuario $id no encontrado")
    }

    fun actualizarUsuario(usuario: Usuario) {
        usuarioRepository.update(usuario)
    }

    fun getEstadisticasUsuario(id: Int): UsuarioEstadisticasDTO {
        getUsuarioPorId(id)
        return UsuarioEstadisticasDTO(
            librosPrestados = reservaRepository.cantidadReservasDuenio(id),
            librosLeidos = reservaRepository.cantidadReservasDelUsuario(id)
        )
    }

}