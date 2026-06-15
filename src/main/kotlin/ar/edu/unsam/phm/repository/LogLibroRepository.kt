package ar.edu.unsam.phm.repository

import ar.edu.unsam.phm.domain.LogLibro
import org.bson.types.ObjectId
import org.springframework.data.mongodb.repository.MongoRepository

interface LogLibroRepository : MongoRepository<LogLibro, String> {
    fun findByLibroId(usuarioId: ObjectId): LogLibro?

    fun findAllByLibroIdIn(bookIds: List<ObjectId>?): List<LogLibro>?
}