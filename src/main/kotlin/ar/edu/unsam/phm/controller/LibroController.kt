package ar.edu.unsam.phm.controller

import ar.edu.unsam.phm.domain.LibroRepository
import ar.edu.unsam.phm.dto.LibroDTO
import ar.edu.unsam.phm.mapper.LibroMapper
import ar.edu.unsam.phm.service.LibroService
import org.springframework.web.bind.annotation.CrossOrigin
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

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
    // GET
    @GetMapping("/libros") //provisional
    fun obtenerLibro() //completar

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
}