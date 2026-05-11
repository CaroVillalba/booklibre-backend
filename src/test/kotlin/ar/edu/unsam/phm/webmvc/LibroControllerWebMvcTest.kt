package ar.edu.unsam.phm.webmvc

import ar.edu.unsam.phm.controller.LibroController
import ar.edu.unsam.phm.exception.ElementDoesNotExistException
import ar.edu.unsam.phm.service.LibroService
import org.mockito.Mockito
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.boot.test.mock.mockito.MockBean
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders
import org.springframework.test.web.servlet.result.MockMvcResultMatchers
import kotlin.test.Test


/*
@WebMvcTest(controllers=[LibroController::class])
class LibroControllerWebMvcTest {
    @MockBean lateinit var libroService: LibroService
    @Autowired lateinit var mockMvc: MockMvc

    @Test
    fun `Test Controller de Libro`() {
        Mockito.`when`(libroService.obtenerActivoPorId(0)).thenAnswer {
            throw ElementDoesNotExistException("Libro 0 no encontrado")}
        mockMvc.perform(MockMvcRequestBuilders.get("/v1/libros/detalle-libro/0"))
            .andExpect(MockMvcResultMatchers.status().isNotFound)
    }
}
*/