package ar.edu.unsam.phm.security

import ar.edu.unsam.phm.repository.LibroRepository
import ar.edu.unsam.phm.repository.ReservaRepository
import org.bson.types.ObjectId
import org.springframework.stereotype.Component

@Component("libroSecurity")
class LibroSecurity(private val libroRepository: LibroRepository) {
    fun esDuenio(id: ObjectId): Boolean {
        val userId = SecurityUtils.getCurrentUserId()
        return libroRepository.findById(id)
            .map { it.duenioId == userId }
            .orElse(false)
    }
}

@Component("reservaSecurity")
class ReservaSecurity(private val reservaRepository: ReservaRepository) {
    fun esTitularDeLaReserva(id: Long): Boolean {
        val autorId = SecurityUtils.getCurrentUserId()
        return reservaRepository.findById(id)
            .map { it.lector.id == autorId }
            .orElse(false)
    }
}

@Component("userSecurity")
class UserSecurity {
    fun esElMismo(id: Long): Boolean {
        val currentUserId = SecurityUtils.getCurrentUserId()
        return id == currentUserId
    }
}