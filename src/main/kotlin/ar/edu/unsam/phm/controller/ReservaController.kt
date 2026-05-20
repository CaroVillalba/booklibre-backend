package ar.edu.unsam.phm.controller

import ar.edu.unsam.phm.dto.FiltroPrestamosDTO
import ar.edu.unsam.phm.dto.PageDTO
import ar.edu.unsam.phm.dto.PrestamoDTO
import ar.edu.unsam.phm.dto.ReservaDTO
import ar.edu.unsam.phm.dto.ReseniaDTO
import ar.edu.unsam.phm.security.SecurityUtils
import ar.edu.unsam.phm.service.ReservaService
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/v1/reservas")
@CrossOrigin(origins = ["http://localhost:5173"])
class ReservaController(private val reservaService: ReservaService) {

    @PostMapping
    fun realizarReserva(@RequestBody dto: ReservaDTO) {
        reservaService.crearReserva(dto)
    }

/*
    @GetMapping("/buscar")
    fun buscar(@RequestParam value: String): List<ReservaDTO> {
        return reservaService.buscar(value)
    }
 */

    /////////////////////////////////////////////PRESTAMOS////////////////////////////////////////////////////

    @GetMapping("/mis-prestamos")
    fun misPrestamos(
        @RequestParam(defaultValue = "") busqueda: String,
        @RequestParam(defaultValue = "PRESTADOS_A_MI") tipo: String,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "4") size: Int,
        @RequestParam(defaultValue = "fechaDesde") sortBy: String,
        @RequestParam(defaultValue = "desc") direction: String
    ): PageDTO<PrestamoDTO> {

        val usuarioId = SecurityUtils.getCurrentUserId()

        println(">>>> [CONTROLLER] El ID que recuperó el JWT es: $usuarioId")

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
    @PreAuthorize("@reservaSecurity.esTitularDeLaReserva(#id)")
    fun agregarResenia(
        @PathVariable id: Long,
        @RequestBody dto: ReseniaDTO,
    ): ResponseEntity<Void> {
        val autorId = SecurityUtils.getCurrentUserId()
        reservaService.agregarResenia(id, dto.rating, dto.texto, autorId)
        return ResponseEntity.status(201).build()
    }
}