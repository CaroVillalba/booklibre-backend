package ar.edu.unsam.phm.controller

import ar.edu.unsam.phm.dto.ReservaDTO
import ar.edu.unsam.phm.service.ReservaService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import ar.edu.unsam.phm.mapper.ReservaMapper
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/v1/reservas")
@CrossOrigin(origins = [
    "http://localhost:5173"
])
class ReservaController(private val reservaService: ReservaService) {

    @GetMapping
    fun obtenerTodas():List<ReservaDTO>{
        return reservaService.obtenerTodas()
    }

    @PostMapping
    fun realizarReserva(@RequestBody dto: ReservaDTO){
        reservaService.crearReserva(dto)
    }

    @GetMapping("Buscar")
    fun buscar(@RequestParam value:String):List<ReservaDTO>{
        return reservaService.buscar(value)
    }
}