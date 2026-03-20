package ar.edu.unsam.phm.dto

//TODO: Se cambia de class a data class. Ojo que esta decisión no repercuta en otros archivos.

data class UsuarioEstadisticasDTO(
    val librosPrestados: Int,
    val librosLeidos: Int
)