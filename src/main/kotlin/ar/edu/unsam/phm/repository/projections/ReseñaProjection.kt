package ar.edu.unsam.phm.repository.projections

interface ReseñaProjection {
    val rating: Double
    val texto: String
    val fecha: String       // ISO string
    val autorNombre: String
}