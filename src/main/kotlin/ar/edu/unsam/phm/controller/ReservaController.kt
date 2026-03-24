package ar.edu.unsam.phm.controller

import ar.edu.unsam.phm.dto.PrestamoDTO
import ar.edu.unsam.phm.dto.ReservaDTO
import ar.edu.unsam.phm.dto.ReseñaDTO
import ar.edu.unsam.phm.service.ReservaService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/v1/reservas")
@CrossOrigin(origins = ["http://localhost:5173"])
class ReservaController(private val reservaService: ReservaService) {

    @GetMapping
    fun obtenerTodas(): List<ReservaDTO> {
        return reservaService.obtenerTodas()
    }

    @PostMapping
    fun realizarReserva(@RequestBody dto: ReservaDTO) {
        reservaService.crearReserva(dto)
    }

    @GetMapping("/buscar")
    fun buscar(@RequestParam value: String): List<ReservaDTO> {
        return reservaService.buscar(value)
    }

    /**
     * Devuelve los préstamos del usuario en dos listas:
     *   - prestadosAMi:  reservas donde el usuario es el lector
     *   - prestadosPorMi: reservas donde el usuario es el dueño del libro
     *
     * TODO: cuando auth esté listo, sacar el @RequestParam usuarioId
     *       y leer el id desde la sesión HTTP, igual que en LibroService.
     */
    @GetMapping("/mis-prestamos")
    fun misPrestamos(@RequestParam usuarioId: Int): Map<String, List<PrestamoDTO>> {
        return reservaService.misPrestamos(usuarioId)
    }

    @PostMapping("/{id}/reseña")
    fun agregarReseña(
        @PathVariable id: Int,
        @RequestBody dto: ReseñaDTO,
        @RequestParam autorId: Int // TODO: reemplazar por sesión cuando auth esté listo
    ): ResponseEntity<Void> {
        reservaService.agregarReseña(id, dto.rating, dto.texto, autorId)
        return ResponseEntity.status(201).build()
    }
}