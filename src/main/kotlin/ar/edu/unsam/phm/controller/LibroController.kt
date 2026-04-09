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
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.time.LocalDate

@RestController
@RequestMapping("/v1/libros")
@CrossOrigin(origins = ["http://localhost:5173"])
class LibroController {
    @Autowired
    private lateinit var libroService: LibroService
    @Autowired
    private lateinit var usuarioService: UsuarioService
    @Autowired
    private lateinit var objectMapper: ObjectMapper

    @PostMapping("/busqueda")
    fun buscarLibros(
        @RequestBody filtros: FiltroLibroDTO,
        @RequestParam userId: Long
    ): PageDTO<LibroDTO> {
        return libroService.buscarLibrosPaginados(filtros, userId)
    }

    @GetMapping("detalle-libro/{id}")
    fun obtenerPorId(
        @PathVariable id: Long,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) desde: LocalDate,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) hasta: LocalDate,
        @RequestParam userId: Long
    ): LibroDTO {
        val libro = libroService.obtenerPorId(id)
        val lector = usuarioService.getUsuarioPorId(userId)
        return LibroMapper.toDTO(libro, lector, desde, hasta)
    }

    @GetMapping("/{id}/reseñas")
    fun obtenerResenias(@PathVariable id: Long): ResponseEntity<List<ReseñaDTO>> {
        val libro = libroService.obtenerPorId(id)
        return ResponseEntity.ok(libro.reseñas().map { ReseñaMapper.toDTO(it) })
    }

    @GetMapping("/{id}/edicion")
    fun obtenerParaEdicion(
        @PathVariable id: Long,
        @RequestParam userId: Long
    ): LibroFormDTO {
        val libro = libroService.obtenerLibroParaEdicion(id, userId)

        return LibroMapper.toLibroAEditarDTO(libro)
    }

    @PostMapping
    fun crearLibro(
        @RequestBody libro: Libro,
        @RequestParam userId: Long
    ) {
        val duenio = usuarioService.getUsuarioPorId(userId)
        libro.duenio = duenio
        libroService.crearLibro(libro)
    }

    @PatchMapping("/{id}")
    fun actualizar(
        @PathVariable id: Long,
        @RequestBody jsonActualizacion: String
    ) {
        val libroExistente = libroService.obtenerPorId(id)
        objectMapper.readerForUpdating(libroExistente).readValue<Libro>(jsonActualizacion)
        libroService.actualizarLibro(libroExistente)
    }

    @DeleteMapping("/{id}")
    fun eliminarLibro(@PathVariable id: Long) : ResponseEntity<Void>{
        libroService.eliminarLibro(id)
        return ResponseEntity.noContent().build()
    }
}