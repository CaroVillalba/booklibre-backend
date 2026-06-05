package ar.edu.unsam.phm.service

import ar.edu.unsam.phm.domain.Libro
import ar.edu.unsam.phm.domain.LogLibro
import ar.edu.unsam.phm.domain.Usuario
import ar.edu.unsam.phm.dto.LibroClicksDTO
import ar.edu.unsam.phm.repository.LogLibroRepository
import org.bson.types.ObjectId
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Service
import java.time.LocalDateTime

@Service
class AnalyticsService {
    @Autowired
    lateinit var logLibroRepository: LogLibroRepository

    fun logDetalleLibroClick(usuario: Usuario, libro: Libro) {
        val log = LogLibro(usuario.nombre, LocalDateTime.now(), libro.id!!)

        logLibroRepository.save(log)
    }

    fun getLibroClicks(libroClicksDTO: LibroClicksDTO): MutableMap<ObjectId, Int> {
        //Query
        val logs = logLibroRepository.findAllByLibroIdIn(libroClicksDTO.librosIds)

        //Crea el mapa ObjectId -> Clicks
        val clicksMap = mutableMapOf<ObjectId, Int>()
        libroClicksDTO.librosIds.forEach { id ->
            logs!!.forEach { log -> println(log.libroId.toString()) }
            clicksMap.put(id, logs.count { log -> log.libroId.toString() == id.toString() })
        }

        return clicksMap
    }
}