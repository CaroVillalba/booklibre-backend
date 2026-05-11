package ar.edu.unsam.phm.controller

import ar.edu.unsam.phm.dto.FiltroPrestamosDTO
import ar.edu.unsam.phm.dto.PageDTO
import ar.edu.unsam.phm.dto.PrestamoDTO
import ar.edu.unsam.phm.dto.ReservaDTO
import ar.edu.unsam.phm.dto.ReseñaDTO
import ar.edu.unsam.phm.security.SecurityUtils
import ar.edu.unsam.phm.service.ReservaService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/v1/reservas")
@CrossOrigin(origins = ["http://localhost:5173"])
class ReservaController(private val reservaService: ReservaService) {


    @PostMapping
    fun realizarReserva(@RequestBody dto: ReservaDTO) {
        reservaService.crearReserva(dto)
    }

    @GetMapping("/buscar")
    fun buscar(@RequestParam value: String): List<ReservaDTO> {
        return reservaService.buscar(value)
    }

    /////////////////////////////////////////////PRESTAMOS////////////////////////////////////////////////////

    @GetMapping("/mis-prestamos")
    fun misPrestamos(
        @RequestParam usuarioId: Long, //Sacar del jwt
        @RequestParam(defaultValue = "") busqueda: String,
        @RequestParam(defaultValue = "PRESTADOS_A_MI") tipo: String,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "4") size: Int,
        @RequestParam(defaultValue = "fechaDesde") sortBy: String,
        @RequestParam(defaultValue = "desc") direction: String
    ): PageDTO<PrestamoDTO> {

        val usuarioId = SecurityUtils.getCurrentUserId()

        val filtros = FiltroPrestamosDTO(
            busqueda = busqueda.ifBlank { null },
            tipo = tipo,
            page = page,
            size = size,
            sortBy = sortBy,
            direction = direction
        )

        return reservaService.misPrestamos(usuarioId, filtros)
    }

    @PostMapping("/{id}/resenia")
    fun agregarResenia(
        @PathVariable id: Long,
        @RequestBody dto: ReseñaDTO,
        @RequestParam autorId: Long
    ): ResponseEntity<Void> {
        val autorId = SecurityUtils.getCurrentUserId()
        reservaService.agregarReseña(id, dto.rating, dto.texto, autorId)
        return ResponseEntity.status(201).build()
    }
}