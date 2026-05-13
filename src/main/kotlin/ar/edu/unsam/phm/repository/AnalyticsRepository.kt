package ar.edu.unsam.phm.repository

//import ar.edu.unsam.phm.domain.UserAnalytics
import ar.edu.unsam.phm.domain.LogLibro
import org.bson.types.ObjectId
import org.springframework.data.mongodb.repository.MongoRepository

//No estoy seguro cual es mejor diseño, si hacer un UserAnalytics por usuario o si tirar los logs a una coleccion y ya
/*
interface AnalyticsRepository : MongoRepository<UserAnalytics, String> {
    fun findByUsuarioId(usuarioId: Long): UserAnalytics?
}
*/

interface LogLibroRepository : MongoRepository<LogLibro, String> {
    fun findByLibroId(usuarioId: ObjectId): LogLibro?

    fun findAllByLibroIdIn(bookIds: List<ObjectId>?): List<LogLibro>?
}