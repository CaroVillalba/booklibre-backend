package ar.edu.unsam.phm.controller

import ar.edu.unsam.phm.domain.Libro
import ar.edu.unsam.phm.dto.LibroClicksDTO
import ar.edu.unsam.phm.dto.LibroDTO
import ar.edu.unsam.phm.service.AnalyticsService
import org.bson.types.ObjectId
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.web.bind.annotation.CrossOrigin
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/v1/analytics")
//@CrossOrigin(origins = ["http://localhost:5173"])
class AnalyticsController {

    @Autowired
    private lateinit var analyticsService: AnalyticsService

    //Es POST porque tengo que pasarle ids de libros por body.
    @PostMapping("/libroClicks")
    fun getLibroClicks(@RequestBody libroClicksDTO: LibroClicksDTO): MutableMap<ObjectId, Int> {
        return analyticsService.getLibroClicks(libroClicksDTO)
    }

}