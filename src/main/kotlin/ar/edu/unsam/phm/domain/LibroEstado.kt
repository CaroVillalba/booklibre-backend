package ar.edu.unsam.phm.domain

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.bson.types.ObjectId

@Entity
@Table(name = "libros_estado")
class LibroEstado(
    val mongoId: ObjectId,
    var activo: Boolean = true
) {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null
}