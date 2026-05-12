package ar.edu.unsam.phm.service

import ar.edu.unsam.phm.domain.Libro
import ar.edu.unsam.phm.domain.LogLibro
import ar.edu.unsam.phm.domain.Usuario
import ar.edu.unsam.phm.repository.AnalyticsRepository
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Service
import java.time.LocalDateTime

@Service
class LogService {
    @Autowired
    lateinit var analyticsRepository: AnalyticsRepository

    fun logDetalleLibroClick(usuario: Usuario, libro: Libro) {
        var log = LogLibro(usuario.nombre, LocalDateTime.now(), libro.id!!)
        println("Usuario ${log.nombreUsuario} acaba de clickear el libro ${log.libroId}????")

        var userAnalytics = analyticsRepository.findByUsuarioId(usuario.id!!)!!
        userAnalytics.addClickLog(log)
        analyticsRepository.save(userAnalytics)
    }
}