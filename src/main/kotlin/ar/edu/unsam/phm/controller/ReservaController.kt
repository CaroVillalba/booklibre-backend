package ar.edu.unsam.phm.controller

import ar.edu.unsam.phm.dto.ReservaDTO
import ar.edu.unsam.phm.service.ReservaService
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/reservas")
class ReservaController(private val reservaService: ReservaService) {

    @GetMapping
    fun obtenerTodas():List<ReservaDTO>{
        return reservaService.obtenerTodas()
    }

    @GetMapping("Buscar")
    fun buscar(@RequestParam value:String):List<ReservaDTO>{
        return reservaService.buscar(value)
    }
}