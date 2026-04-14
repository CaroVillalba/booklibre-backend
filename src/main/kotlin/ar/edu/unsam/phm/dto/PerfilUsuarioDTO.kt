package ar.edu.unsam.phm.dto

import ar.edu.unsam.phm.domain.TipoUsuario
import java.time.LocalDate

data class PerfilUsuarioDTO(
    var id: Long?,
    var nombre : String,
    var descripcion : String,
    var email : String,
    var celular : String,
    var ciudad : String,
    var tipoUsuario : TipoUsuario, //ÍDEM UsuarioActualizacion (se puede dejar)
    var biblioKarmas : Int,
    var fotoPerfil : String?,
    var fechaRegistro: LocalDate,
    val librosPrestados: Long,
    val librosLeidos: Long
)
