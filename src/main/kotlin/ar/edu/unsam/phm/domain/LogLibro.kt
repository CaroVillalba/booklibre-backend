package ar.edu.unsam.phm.domain

import jakarta.persistence.Entity
import jakarta.persistence.Id
import org.bson.types.ObjectId
import java.time.LocalDateTime
import java.util.UUID

@Entity
class LogLibro (
    val nombreUsuario: String,
    val tiempo: LocalDateTime,
    val libroId: ObjectId
){
    @Id
    val id: UUID? = null
}