package ar.edu.unsam.phm.repository

import ar.edu.unsam.phm.domain.Libro
import ar.edu.unsam.phm.domain.UserAnalytics
import ar.edu.unsam.phm.domain.Usuario
import org.springframework.data.mongodb.core.mapping.Document
import org.springframework.data.mongodb.repository.MongoRepository
import org.springframework.stereotype.Repository

interface AnalyticsRepository : MongoRepository<UserAnalytics, String> {
    fun findByUsuarioId(usuarioId: Long): UserAnalytics?
}