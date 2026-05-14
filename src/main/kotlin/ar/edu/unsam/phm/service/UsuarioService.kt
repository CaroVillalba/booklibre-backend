package ar.edu.unsam.phm.service

import ar.edu.unsam.phm.domain.TipoUsuario
//import ar.edu.unsam.phm.domain.UserAnalytics
import ar.edu.unsam.phm.domain.Usuario
import ar.edu.unsam.phm.repository.UsuarioRepository
import ar.edu.unsam.phm.dto.PerfilUsuarioDTO
import ar.edu.unsam.phm.dto.UsuarioActualizacionDTO
import ar.edu.unsam.phm.dto.UsuarioDTO
import ar.edu.unsam.phm.exception.BusinessException
import ar.edu.unsam.phm.exception.UserNotFoundException
import ar.edu.unsam.phm.mapper.UsuarioMapper
//import ar.edu.unsam.phm.repository.AnalyticsRepository
import ar.edu.unsam.phm.repository.LibroRepository
import ar.edu.unsam.phm.repository.ReservaRepository
import jakarta.transaction.Transactional
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Service
import java.time.LocalDate

@Service
class UsuarioService {
    @Autowired
    lateinit var usuarioRepository: UsuarioRepository
    @Autowired
    lateinit var libroRepository: LibroRepository

    @Autowired
    lateinit var reservaRepository: ReservaRepository


    //@Autowired
    //lateinit var analyticsRepository: AnalyticsRepository


    private fun validarCambioTipoUsuario(usuario: Usuario, nuevoTipo: TipoUsuario) {
        val tipoActual = usuario.tipoUsuario

        if (tipoActual == nuevoTipo) return

        val hoy = LocalDate.now()
        val tieneReservasActivasOFuturas = reservaRepository.existsByLectorIdAndFechaHastaGreaterThanEqual(usuario.id!!, hoy)
        val tieneLibrosCargados = libroRepository.existsByDuenioIdAndActivoTrue(usuario.id)

        val pierdeRolLector = (tipoActual == TipoUsuario.LECTOR || tipoActual == TipoUsuario.LECTOR_PUBLICADOR) && nuevoTipo == TipoUsuario.PUBLICADOR

        if (pierdeRolLector && tieneReservasActivasOFuturas) throw BusinessException("No se puede cambiar el tipo de usuario: tiene reservas activas o futuras como lector")

        val pierdeRolPublicador = (tipoActual == TipoUsuario.PUBLICADOR || tipoActual == TipoUsuario.LECTOR_PUBLICADOR) && nuevoTipo == TipoUsuario.LECTOR

        if (pierdeRolPublicador && tieneLibrosCargados) throw BusinessException("No se puede cambiar el tipo de usuario: tiene libros cargados a su nombre")
    }

    private fun validarEmail(nuevoEmail: String, usuarioExistente: Usuario){
        if (usuarioExistente.email == nuevoEmail) return

        val yaExiste = usuarioRepository.existsByEmail(nuevoEmail)

        if (yaExiste){
            throw BusinessException("Ya existe un usuario con ese email")
        }
    }

    private fun validarDatos(dto: UsuarioActualizacionDTO){
        if (dto.ciudad.isBlank()) throw BusinessException("La ciudad no puede quedar vacia")
        if (dto.celular.isBlank()) throw IllegalArgumentException("El celular no puede quedar vacio")
    }

    fun getUsuarioPorId(id: Long): Usuario {
       return usuarioRepository.findById(id).orElseThrow { UserNotFoundException("Usuario $id no encontrado") }
    }

    fun getUsuarioPorEmail(email: String): Usuario? = usuarioRepository.findByEmail(email)

    @Transactional(rollbackOn = [Exception::class])
    fun actualizarUsuario(id: Long, dto: UsuarioActualizacionDTO) : UsuarioDTO {
        val usuarioExistente = getUsuarioPorId(id)
        validarCambioTipoUsuario(usuarioExistente, dto.tipoUsuario)
        validarEmail(dto.email,usuarioExistente)
        validarDatos(dto)

        val usuarioActualizado = UsuarioMapper.toUpdateEntity(usuarioExistente,dto)
        val usuarioGuardado = usuarioRepository.save(usuarioActualizado)
        return UsuarioMapper.toDTO(usuarioGuardado)
    }

    fun getPerfilUsuario(id: Long): PerfilUsuarioDTO {
        val usuario = getUsuarioPorId(id)
        val librosIds = libroRepository.findByDuenioId(id)
            .map { it.id }
        val librosLeidos = reservaRepository.countByLectorId(id)
        val librosPrestados = reservaRepository.countByLibroIdIn(librosIds)
        return UsuarioMapper.toPerfilUsuarioDTO(usuario, librosLeidos, librosPrestados)
    }
}