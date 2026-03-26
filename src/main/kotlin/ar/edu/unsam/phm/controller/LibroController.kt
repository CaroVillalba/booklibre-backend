package ar.edu.unsam.phm.controller

import ar.edu.unsam.phm.domain.Libro
import ar.edu.unsam.phm.dto.FiltroLibroDTO
import ar.edu.unsam.phm.dto.LibroDTO
import ar.edu.unsam.phm.dto.LibroFormDTO
import ar.edu.unsam.phm.dto.PageDTO
import ar.edu.unsam.phm.dto.ReseñaDTO
import ar.edu.unsam.phm.mapper.LibroMapper
import ar.edu.unsam.phm.mapper.ReseñaMapper
import ar.edu.unsam.phm.service.LibroService
import ar.edu.unsam.phm.service.UsuarioService
import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.time.LocalDate

@RestController
@RequestMapping("/v1/libros")
@CrossOrigin(origins = ["http://localhost:5173"])
class LibroController(
    private val libroService: LibroService,
    private val objectMapper: ObjectMapper,
) {
    @PostMapping("/busqueda")
    fun buscarLibros(
        @RequestBody filtros: FiltroLibroDTO,
        @RequestParam userId: Int  // ← El frontend envía el userId
    ): PageDTO<LibroDTO> {
        return libroService.buscarLibrosPaginados(filtros, userId)
    }

    @GetMapping("detalle-libro/{id}")
    fun obtenerPorId(
        @PathVariable id: Int,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) desde: LocalDate,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) hasta: LocalDate,
        @RequestParam userId: Int  // ← El frontend envía el userId
    ): LibroDTO {
        val libro = libroService.obtenerPorId(id)
        val lector = libroService.getLectorActual(userId)
        return LibroMapper.toDTO(libro, lector, desde, hasta)
    }

    //TODO:ver q pasa cuando devuelve una lista vacía y recordar propagar eso al front

    @GetMapping("/{id}/reseñas")
    fun obtenerReseñas(@PathVariable id: Int): ResponseEntity<List<ReseñaDTO>> {
        val libro = libroService.obtenerPorId(id)
        return ResponseEntity.ok(libro.reseñas().map { ReseñaMapper.toDTO(it) })
    }

    @GetMapping("/{id}/edicion")
    fun obtenerParaEdicion(
        @PathVariable id: Int,
        @RequestParam userId: Int
    ): LibroFormDTO {
        val libro = libroService.obtenerLibroParaEdicion(id, userId)

        return LibroMapper.toLibroAEditarDTO(libro)
    }

    /*@PostMapping
    fun crearLibro(
        @RequestBody libro: Libro,
        @RequestParam duenioId: Int //Cuando esté el login implementado, esto se reemplazaría por el usuario de la sesión en lugar del query param. Así que esto ES TEMPORAL
    ) {
        val duenio = usuarioService.getUsuarioPorId(duenioId)
        libro.duenio = duenio
        libroService.crearLibro(libro)
    }*/

    @PostMapping
    fun crearLibro(
        @RequestBody libro: Libro,
        @RequestParam userId: Int  // ← Ahora usa el userId del usuario logueado
    ) {
        val duenio = libroService.getLectorActual(userId)
        libro.duenio = duenio
        libroService.crearLibro(libro)
    }

    @PatchMapping("/{id}")
    fun actualizar(
        @PathVariable id: Int,
        @RequestBody jsonActualizacion: String
    ) {
        val libroExistente = libroService.obtenerPorId(id)
        objectMapper.readerForUpdating(libroExistente).readValue<Libro>(jsonActualizacion)
        libroService.actualizarLibro(libroExistente)
    }

    @DeleteMapping("/{id}")
    fun eliminarLibro(@PathVariable id: Int) : ResponseEntity<Void>{
        libroService.eliminarLibro(id)
        return ResponseEntity.noContent().build()
    }
}