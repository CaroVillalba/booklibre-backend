package ar.edu.unsam.phm.controller

import ar.edu.unsam.phm.domain.UsuarioRepository
import ar.edu.unsam.phm.dto.LibroDTO
import ar.edu.unsam.phm.mapper.LibroMapper
import ar.edu.unsam.phm.service.LibroService
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.web.bind.annotation.CrossOrigin
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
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
    private val usuarioRepository: UsuarioRepository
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
        return libroService.buscarLibros(
            titulo,
            generos?.split(",")?.map { it.trim() },
            paginasMin,
            paginasMax,
            isbn,
            desde,
            hasta,
            prestadoPorUsuario
        ).map { (libro, rating) -> LibroMapper.toDTO(libro, rating) }
        ).map { (libro, lector) -> LibroMapper.toDTO(libro, lector, desde, hasta) }
    }

    @GetMapping("detalle-libro/{id}")
    fun obtenerPorId(@PathVariable id: Int): LibroDTO {
        val (libro, rating) = libroService.obtenerPorId(id)
        return LibroMapper.toDTO(libro, rating)
        val libro = libroService.obtenerPorId(id)
        val lector = libroService.getLectorActual()
        // TODO: cuando auth esté listo, reemplazar getLectorActual() por getLectorActual(request)
        // Sin rango de reserva en este contexto, se usa hoy/hoy como placeholder (1 día mínimo)
        val hoy = LocalDate.now()
        return LibroMapper.toDTO(libro, lector, hoy, hoy)
    }

    // PUT
    /*@PutMapping("/{id}")
    fun actualizar(@PathVariable id: Int, @RequestBody dto: LibroDTO) {
        val libroViejo = libroService.obtenerPorId(id)
        val libroActualizado = LibroMapper.updateEntity(dto, libroViejo)
        libroService.actualizarLibro(libroActualizado)
    }
*/
    //POSIBLES CAMBIOS DEL POST Y EL PUT LUEGO DE VERIFICAR QUE LA CONEXIÓN Y LOS GET ANDAN BIEN

   /* @PostMapping
    fun crearLibro(
        @RequestBody dto: LibroDTO,
        @RequestParam duenioId: Int //Cuando esté el login implementado, esto se reemplazaría por el usuario de la sesión en lugar del query param. Así que esto ES TEMPORAL
    ) {
        val duenio = usuarioRepository.getById(duenioId)
            ?: throw ElementDoesNotExistException("Usuario $duenioId no encontrado")
        val libro = LibroMapper.toEntity(dto, duenio)
        libroService.crearLibro(libro)
    }

    @PutMapping("/{id}")
    fun actualizar(@PathVariable id: Int, @RequestBody dto: LibroDTO) {
        val libroExistente = libroService.obtenerPorId(id)
        val libroActualizado = LibroMapper.updateEntity(dto, libroExistente)
        libroService.actualizarLibro(libroActualizado)
    }*/

}