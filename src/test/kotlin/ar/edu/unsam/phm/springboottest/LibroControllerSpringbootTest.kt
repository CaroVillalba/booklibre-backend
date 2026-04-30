package ar.edu.unsam.phm.springboottest

import ar.edu.unsam.phm.domain.EstadoLibro
import ar.edu.unsam.phm.domain.Genero
import ar.edu.unsam.phm.domain.Idioma
import ar.edu.unsam.phm.domain.Libro
import ar.edu.unsam.phm.domain.LibroComun
import ar.edu.unsam.phm.mapper.LibroMapper
import ar.edu.unsam.phm.repository.LibroRepository
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule
import io.kotest.core.annotation.DisplayName
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders
import org.springframework.test.web.servlet.result.MockMvcResultMatchers
import java.time.LocalDate
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
@DisplayName("Springboot Tests de la linea del Libro")
class LibroControllerSpringbootTest {
    @Autowired lateinit var mockMvc: MockMvc
    @Autowired lateinit var libroRepository: LibroRepository

    val objectMapper = ObjectMapper()

    init {
        objectMapper.registerModule(JavaTimeModule());
    }

    @Test
    fun `Al tratar de obtener un libro que no existe da un 404`() {
        mockMvc.perform(MockMvcRequestBuilders.get("/v1/libros/detalle-libro/12345")
            .param("desde", LocalDate.now().toString())
            .param("hasta", LocalDate.now().toString())
            .param("userId", "1"))
        .andExpect(MockMvcResultMatchers.status().isNotFound)
    }

    @Test
    fun `Al tratar de obtener el libro 1 te devuelve el libro 1`() {
        var libro1 = libroRepository.findById(1).get()

        var serializado = objectMapper.writeValueAsString(
            LibroMapper.toDTO(libro1).apply {
                this.bibliokarma = 1381 //Esto cambia depende el calculo de los bibliocarmmas
            }
        )

        mockMvc.perform(MockMvcRequestBuilders.get("/v1/libros/detalle-libro/1")
            .param("desde", LocalDate.now().toString())
            .param("hasta", LocalDate.now().toString())
            .param("userId", "1"))
            .andExpect(MockMvcResultMatchers.status().isOk)
            .andExpect(MockMvcResultMatchers.content().json(serializado))
    }

    @Test
    fun `creacion, actualizacion, eliminacion de libro test`() {
        //Crea un libro de testeo
        mockMvc.perform(MockMvcRequestBuilders.post("/v1/libros")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(
                LibroComun(
                    "https://idk.com","TituloCreadoPorElTest","descripcion", Genero.CIENCIA_FICCION,
                    "autor",123,"1234567890123", Idioma.ESPANOL,"editorial",
                    LocalDate.now(), EstadoLibro.EXCELENTE
                )))
            .param("userId","1"))
        .andExpect(MockMvcResultMatchers.status().isOk)

        var libroCreado = libroRepository.findByTituloOrAutorIgnoreCaseAndActivoTrue("TituloCreadoPorElTest","autor").getOrNull(0)
        assertTrue(libroCreado != null)
        assertTrue(libroCreado.activo)

        var libroCreadoId = libroCreado.id

        //

        //Ahora se elimina (deshabilita el libro)
        mockMvc.perform(MockMvcRequestBuilders.delete("/v1/libros/${libroCreadoId}"))
            .andExpect(MockMvcResultMatchers.status().isNoContent)

        libroCreado = libroRepository.findById(libroCreadoId!!).get()
        assertFalse(libroCreado.activo)
    }
}