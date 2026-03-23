package ar.edu.unsam.phm.controller

import ar.edu.unsam.phm.domain.Libro
import ar.edu.unsam.phm.domain.UsuarioRepository
import ar.edu.unsam.phm.dto.LibroDTO
import ar.edu.unsam.phm.exception.UserConflictError
import ar.edu.unsam.phm.mapper.LibroMapper
import ar.edu.unsam.phm.service.LibroService
import ar.edu.unsam.phm.service.UsuarioService
import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.web.bind.annotation.CrossOrigin
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.time.LocalDate

@RestController
@RequestMapping("/v1/libros")
@CrossOrigin(origins = ["http://localhost:5173"])
class LibroController(
    private val libroService: LibroService,
    private val objectMapper: ObjectMapper,
    private val usuarioService: UsuarioService
) {
    @GetMapping
    fun buscarLibros(
        @RequestParam(required = false) titulo: String?,
        @RequestParam(required = false) generos: String?,
        @RequestParam(required = false) paginasMin: Int?,
        @RequestParam(required = false) paginasMax: Int?,
        @RequestParam(required = false) isbn: String?,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) desde: LocalDate,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) hasta: LocalDate,
        @RequestParam(required = false) prestadoPorUsuario: String?
    ): List<LibroDTO> {
        val libros = libroService.buscarLibros(
            titulo,
            generos?.split(",")?.map { it.trim() },
            paginasMin,
            paginasMax,
            isbn,
            desde,
            hasta,
            prestadoPorUsuario
        )

        val lector = libroService.getLectorActual()

        return libros.map { LibroMapper.toDTO(it, lector, desde, hasta) }
    }

    @GetMapping("detalle-libro/{id}")
    fun obtenerPorId(
        @PathVariable id: Int,
        @RequestParam(required= false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) desde: LocalDate,
        @RequestParam(required= false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) hasta: LocalDate,
    ): LibroDTO {
        val (libro, rating) = libroService.obtenerPorId(id) //sacar rating

        val lector = libroService.getLectorActual()
        // TODO: cuando auth esté listo, reemplazar getLectorActual() por getLectorActual(request)
        // Sin rango de reserva en este contexto, se usa hoy/hoy como placeholder (1 día mínimo)
        //val hoy = LocalDate.now()
        return LibroMapper.toDTO(libro,  lector, desde, hasta)
    }

    @PostMapping
    fun crearLibro(
        @RequestBody libro: Libro,
        @RequestParam duenioId: Int //Cuando esté el login implementado, esto se reemplazaría por el usuario de la sesión en lugar del query param. Así que esto ES TEMPORAL
    ) {
        val duenio = usuarioService.getUsuarioPorId(duenioId)
            ?: throw UserConflictError("Usuario $duenioId no encontrado", "Usuario")

        libro.duenio = duenio

        libroService.crearLibro(libro)
    }

    @PatchMapping("/{id}")
    fun actualizar(
        @PathVariable id: Int,
        @RequestBody jsonActualizacion: String
    ) {
        val (libroExistente, _) = libroService.obtenerPorId(id)

        objectMapper.readerForUpdating(libroExistente).readValue<Libro>(jsonActualizacion)

        libroService.actualizarLibro(libroExistente)
    }

}