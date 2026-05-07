package ar.edu.unsam.phm.repository

import ar.edu.unsam.phm.domain.Reserva
import org.bson.types.ObjectId
import org.springframework.data.mongodb.repository.MongoRepository

interface ReservaRepository : MongoRepository<Reserva, ObjectId> {


}