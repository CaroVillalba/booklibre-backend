package ar.edu.unsam.phm.dto

interface EstadoCatalogoProjection {
    fun getTotal(): Int?
    fun getPrestados(): Int?
    fun getDisponiblesNuncaReservados(): Int?
    fun getDisponiblesReservadosAFuturo(): Int?
    fun getDisponiblesDevueltos(): Int?
}