package ar.edu.unsam.phm.controller

import ar.edu.unsam.phm.domain.LibroRepository
import ar.edu.unsam.phm.dto.LibroDTO
import ar.edu.unsam.phm.mapper.LibroMapper
import ar.edu.unsam.phm.dto.LibroDTO
import ar.edu.unsam.phm.service.LibroService
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.web.bind.annotation.CrossOrigin
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.time.LocalDate

@RestController
@RequestMapping("/v1/local")
@CrossOrigin(origins = [
    "http://localhost:5173",
    "http://localhost:5174"
])
class LibroController (
    private val libroService: LibroService,
    private val libroRepository: LibroRepository
) {

    // POST
    @PostMapping
        fun crearLibro(@RequestBody dto: LibroDTO) {
            val libro = LibroMapper.toEntity(dto)
            libroService.crearLibro(libro)
    }

    // PUT
    @PutMapping("/{id}")
    fun actualizar(@PathVariable id: Int, @RequestBody dto: LibroDTO) {
        val libroViejo = libroService.obtenerPorId(id)
        val libroActualizado = LibroMapper.updateEntity(dto, libroViejo)
        libroService.actualizarLibro(libroActualizado)
    }
    @GetMapping("/libros")
    fun buscarLibros(
        @RequestParam(required = false) titulo: String?,
        @RequestParam(required = false) generos: String?,
        @RequestParam(required = false) paginasMin: Int?,
        @RequestParam(required = false) paginasMax: Int?,
        @RequestParam(required = false) isbn: String?,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) desde: LocalDate?,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) hasta: LocalDate?,
        @RequestParam(required = false) prestadoPorUsuario: String?
    ): List<LibroDTO> {
        val hoy = LocalDate.now()
        return libroService.buscarLibros(
            titulo = titulo,
            generos = generos?.split(",")?.map { it.trim() },
            paginasMin = paginasMin,
            paginasMax = paginasMax,
            isbn = isbn,
            desde = desde ?: hoy,
            hasta = hasta ?: hoy,
            prestadoPorUsuario = prestadoPorUsuario
        )
    }

    @GetMapping("/libros/{id}")
    fun getById(@PathVariable id: Int): LibroDTO = libroService.getById(id)

}