package ar.edu.unsam.phm.controller

import ar.edu.unsam.phm.domain.Libro
import ar.edu.unsam.phm.dto.FiltroLibroDTO
import ar.edu.unsam.phm.dto.LibroDTO
import ar.edu.unsam.phm.dto.LibroFormDTO
import ar.edu.unsam.phm.dto.PageDTO
import ar.edu.unsam.phm.dto.ReseniaPageDTO
import ar.edu.unsam.phm.mapper.LibroMapper
import ar.edu.unsam.phm.mapper.ReseñaMapper
import ar.edu.unsam.phm.service.LibroService
import ar.edu.unsam.phm.service.ReservaService
import ar.edu.unsam.phm.service.UsuarioService
import ar.edu.unsam.phm.service.helpers.BibliokarmaCalculator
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
    private lateinit var reservaService: ReservaService

    @Autowired
    private lateinit var libroService: LibroService
    @Autowired
    private lateinit var usuarioService: UsuarioService
    @Autowired
    private lateinit var objectMapper: ObjectMapper

    /////////////////////////////////////HOME/////////////////////////////////////

    //Búsqueda de Libros desde Home:

    @PostMapping("/busqueda")
    fun buscarLibros(
        @RequestBody filtros: FiltroLibroDTO,
        @RequestParam userId: Long
    ): PageDTO<LibroDTO> {
        return libroService.buscarLibrosPaginados(filtros, userId)
    }

    /////////////////////////////////////DETALLE-LIBRO/////////////////////////////////////

    //Búsqueda de Libro por ID desde detalle

    @GetMapping("detalle-libro/{id}")
    fun obtenerPorId(
        @PathVariable id: Long,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) desde: LocalDate?,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) hasta: LocalDate?,
        @RequestParam userId: Long
    ): LibroDTO {
        val libro = libroService.obtenerActivoPorId(id)
        val lector = usuarioService.getUsuarioPorId(userId)

        val fechaDesde = desde ?: LocalDate.now()
        val fechaHasta = hasta ?: fechaDesde.plusDays(1)

        val reservasTotales = libro.reservas.size

        val bibliokarmaCalculado = BibliokarmaCalculator.calcular(
            libro,
            lector,
            reservasTotales,
            fechaDesde,
            fechaHasta
        )

        return LibroMapper.toDTO(libro).copy(
            bibliokarma = bibliokarmaCalculado
        )
    }

    //Obtención de reseñas para visualizar en el detalle del Libro

    @GetMapping("/{id}/reseñas/{pageNumber}")
    fun obtenerResenias(@PathVariable id: Long, @PathVariable pageNumber: Int): ResponseEntity<ReseniaPageDTO> {
        val resenias = reservaService.obtenerReseñasPaginadasPorId(id, pageNumber, 5)
        return ResponseEntity.ok(ReseñaMapper.toPageDTO(resenias) )
    }

    //Este es para las dos reseñas de la pagina de detalles
    @GetMapping("/{id}/reseñasViewDetalles")
    fun obtenerReseniasViewDetalles(@PathVariable id: Long): ResponseEntity<ReseniaPageDTO> {
        val resenias = reservaService.obtenerReseñasPaginadasPorId(id, 0, 2)
        return ResponseEntity.ok(ReseñaMapper.toPageDTO(resenias) )
    }

    /////////////////////////////////////EDITAR-LIBRO/////////////////////////////////////

    //Obtención del Libro por ID para edición

    @GetMapping("/{id}/edicion")
    fun obtenerParaEdicion(
        @PathVariable id: Long,
        @RequestParam userId: Long
    ): LibroFormDTO {
        val libro = libroService.obtenerLibroParaEdicion(id, userId)

        return LibroMapper.toLibroAEditarDTO(libro)
    }

    //Creación del Libro

    @PostMapping
    fun crearLibro(
        @RequestBody libro: Libro,
        @RequestParam userId: Long
    ) {
        libroService.crearLibro(libro, userId)
    }

    //Actualización del Libro

    @PatchMapping("/{id}")
    fun actualizar(
        @PathVariable id: Long,
        @RequestBody jsonActualizacion: String
    ) {
        val libroExistente = libroService.obtenerActivoPorId(id)
        objectMapper.readerForUpdating(libroExistente).readValue<Libro>(jsonActualizacion)
        libroService.actualizarLibro(libroExistente)
    }

    /////////////////////////////////////PERFIL DE USUARIO/////////////////////////////////////

    //Eliminación del Libro

    @DeleteMapping("/{id}")
    fun eliminarLibro(@PathVariable id: Long) : ResponseEntity<Void>{
        libroService.eliminarLibro(id)
        return ResponseEntity.noContent().build()
    }
}