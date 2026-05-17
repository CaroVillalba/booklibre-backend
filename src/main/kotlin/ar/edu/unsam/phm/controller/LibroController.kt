package ar.edu.unsam.phm.controller

import ar.edu.unsam.phm.domain.Libro
import ar.edu.unsam.phm.dto.FiltroLibroDTO
import ar.edu.unsam.phm.dto.LibroDTO
import ar.edu.unsam.phm.dto.LibroFormDTO
import ar.edu.unsam.phm.dto.PageDTO
import ar.edu.unsam.phm.dto.ReseniaPageDTO
import ar.edu.unsam.phm.mapper.LibroMapper
import ar.edu.unsam.phm.mapper.ReseniaMapper

import ar.edu.unsam.phm.security.SecurityUtils

//import ar.edu.unsam.phm.mapper.ReseñaMapper
import ar.edu.unsam.phm.service.LibroService
import ar.edu.unsam.phm.service.AnalyticsService
import ar.edu.unsam.phm.service.ReservaService
import ar.edu.unsam.phm.service.UsuarioService
import ar.edu.unsam.phm.service.helpers.BibliokarmaCalculator
import com.fasterxml.jackson.databind.ObjectMapper
import org.bson.types.ObjectId
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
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
    @Autowired
    private lateinit var analyticsService: AnalyticsService

    /////////////////////////////////////HOME/////////////////////////////////////

    //Búsqueda de Libros desde Home:
    @PostMapping("/busqueda")
    fun buscarLibros(
        @RequestBody filtros: FiltroLibroDTO
    ): PageDTO<LibroDTO> {
        val usuarioId = SecurityUtils.getCurrentUserId()
        return libroService.buscarLibrosPaginados(filtros, usuarioId)
    }


    /////////////////////////////////////DETALLE-LIBRO/////////////////////////////////////

    //Búsqueda de Libro por ID desde detalle

    @GetMapping("detalle-libro/{id}")
    fun obtenerPorId(
        @PathVariable id: ObjectId,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) desde: LocalDate?,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) hasta: LocalDate?,
    ): LibroDTO {
        val userId = SecurityUtils.getCurrentUserId()

        val libro = libroService.obtenerActivoPorId(id)
        val lector = usuarioService.getUsuarioPorId(userId)
        val duenio = usuarioService.getUsuarioPorId(libro.duenioId!!)

        //Dataminer de clicks
        analyticsService.logDetalleLibroClick(lector, libro)

        val fechaDesde = desde ?: LocalDate.now()
        val fechaHasta = hasta ?: fechaDesde.plusDays(1)

        val reservasTotales = libro.cantidadDeReservas

        val bibliokarmaCalculado = BibliokarmaCalculator.calcular(
            libro,
            lector,
            reservasTotales,
            fechaDesde,
            fechaHasta
        )

        return LibroMapper.toDTO(libro).copy(
            bibliokarma = bibliokarmaCalculado,
            duenioNombre = duenio.nombre
        )
    }

    //Obtención de reseñas para visualizar en el detalle del Libro

    @GetMapping("/{id}/resenias/{pageNumber}")
    fun obtenerResenias(@PathVariable id: ObjectId, @PathVariable pageNumber: Int): ResponseEntity<ReseniaPageDTO> {
        val resenias = reservaService.obtenerReseniasPaginadasPorId(id, pageNumber, 5)
        return ResponseEntity.ok(ReseniaMapper.toPageDTO(resenias) )
    }

    /////////////////////////////////////EDITAR-LIBRO/////////////////////////////////////

    //Obtención del Libro por ID para edición

    @GetMapping("/{id}/edicion")
    @PreAuthorize("@libroSecurity.esDuenio(#id)")
    fun obtenerParaEdicion(
        @PathVariable id: ObjectId
    ): LibroFormDTO {
        val userId = SecurityUtils.getCurrentUserId()

        val libro = libroService.obtenerLibroParaEdicion(id, userId)

        return LibroMapper.toLibroAEditarDTO(libro)
    }

    //Creación del Libro

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun crearLibro(
        @RequestBody libro: Libro
    ) {
        val userId = SecurityUtils.getCurrentUserId()
        libroService.crearLibro(libro, userId)
    }

    //Actualización del Libro

    @PatchMapping("/{id}")
    @PreAuthorize("@libroSecurity.esDuenio(#id)")
    fun actualizar(
        @PathVariable id: ObjectId,
        @RequestBody jsonActualizacion: String
    ) {
        val libroExistente = libroService.obtenerActivoPorId(id)
        objectMapper.readerForUpdating(libroExistente).readValue<Libro>(jsonActualizacion)
        libroService.actualizarLibro(libroExistente)
    }

    /////////////////////////////////////PERFIL DE USUARIO/////////////////////////////////////

    //Eliminación del Libro

    @DeleteMapping("/{id}")
    @PreAuthorize("@libroSecurity.esDuenio(#id)")
    fun eliminarLibro(@PathVariable id: ObjectId) : ResponseEntity<Void>{
        libroService.eliminarLibro(id)
        return ResponseEntity.noContent().build()
    }
}