package ar.edu.unsam.phm.service

import ar.edu.unsam.phm.domain.Libro
import ar.edu.unsam.phm.domain.LogLibro
import ar.edu.unsam.phm.domain.Usuario
import ar.edu.unsam.phm.dto.LibroClicksDTO
//import ar.edu.unsam.phm.repository.AnalyticsRepository
import ar.edu.unsam.phm.repository.LogLibroRepository
import org.bson.types.ObjectId
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Service
import java.time.LocalDateTime

@Service
class AnalyticsService {
    //@Autowired
    //lateinit var analyticsRepository: AnalyticsRepository

    @Autowired
    lateinit var logLibroRepository: LogLibroRepository

    fun logDetalleLibroClick(usuario: Usuario, libro: Libro) {
        var log = LogLibro(usuario.nombre, LocalDateTime.now(), libro.id!!)
        println("Usuario ${log.nombreUsuario} acaba de clickear el libro ${log.libroId}????")

        //var userAnalytics = analyticsRepository.findByUsuarioId(usuario.id!!)!!
        //userAnalytics.addClickLog(log)
        //analyticsRepository.save(userAnalytics)

        logLibroRepository.save(log)
    }

    fun getLibroClicks(libroClicksDTO: LibroClicksDTO): MutableMap<ObjectId, Int> {
        //Query
        var logs = logLibroRepository.findAllByLibroIdIn(libroClicksDTO.librosIds)

        //Crea el mapa ObjectId -> Clicks
        var clicksMap = mutableMapOf<ObjectId, Int>()
        libroClicksDTO.librosIds.forEach { id ->
            logs!!.forEach { log -> println(log!!.libroId.toString()) }
            clicksMap.put(id, logs?.count { log -> log!!.libroId.toString() == id.toString() } ?: 69)
        }

        return clicksMap
    }
}