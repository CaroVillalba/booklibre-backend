package ar.edu.unsam.phm.domain

import jakarta.persistence.Entity
import jakarta.persistence.Id
import org.bson.types.ObjectId
import org.springframework.data.mongodb.core.mapping.Document
import java.time.LocalDateTime
import java.util.UUID

@Document("analytics/clicksLibro")
class LogLibro (
    val nombreUsuario: String,
    val tiempo: LocalDateTime,
    val libroId: ObjectId
){
    @Id
    var id: ObjectId? = null
}