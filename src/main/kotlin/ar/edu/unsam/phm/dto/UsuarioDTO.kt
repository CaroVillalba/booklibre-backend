package ar.edu.unsam.phm.dto

import ar.edu.unsam.phm.domain.Reserva
import ar.edu.unsam.phm.domain.TipoUsuario

data class UsuarioDTO (
        var id: Int?,
        var nombre : String,
        var descripcion : String,
        var email : String,
        var celular : Int,
        var ciudad : String,
        var tipoUsuario : TipoUsuario,
        var reservas : MutableList<Reserva>,
        var biblioKarmas : Int,
)