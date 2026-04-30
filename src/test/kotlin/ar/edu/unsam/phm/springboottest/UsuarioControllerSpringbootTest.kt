package ar.edu.unsam.phm.springboottest

import ar.edu.unsam.phm.domain.Usuario
import ar.edu.unsam.phm.dto.UsuarioActualizacionDTO
import ar.edu.unsam.phm.mapper.UsuarioMapper
import ar.edu.unsam.phm.repository.UsuarioRepository
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule
import com.fasterxml.jackson.module.kotlin.KotlinModule
import io.kotest.core.annotation.DisplayName
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders
import org.springframework.test.web.servlet.result.MockMvcResultMatchers
import kotlin.test.assertEquals


@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
@DisplayName("Springboot Tests de la rama del Usuario")
class UsuarioControllerSpringbootTest {
    @Autowired lateinit var mockMvc: MockMvc
    @Autowired lateinit var usuarioRepository: UsuarioRepository

    val objectMapper = ObjectMapper()

    init {
        objectMapper.registerModule(JavaTimeModule());
    }

    @Test
    fun `Al tratar de obtener un usuario que no existe da un 404`() {
        mockMvc.perform(MockMvcRequestBuilders.get("/v1/usuario/345435"))
            .andExpect(MockMvcResultMatchers.status().isNotFound)
    }

    @Test
    fun `Al tratar de obtener el usuario 1 trae el usuario 1`() {
        var usuario1: Usuario = usuarioRepository.findById(1L).get()

        mockMvc.perform(MockMvcRequestBuilders.get("/v1/usuario/1"))
            .andExpect(MockMvcResultMatchers.status().isOk)
            .andExpect(MockMvcResultMatchers.content().json(
                objectMapper.writeValueAsString(UsuarioMapper.toDTO(usuario1))))
    }

    /*
    @Test
    fun `Puede actualizar el usuario 1`() {
        var usuario1: Usuario = usuarioRepository.findById(1L).get()
        var serialized = objectMapper.writeValueAsString(
            UsuarioActualizacionDTO(
                "Hatsune Miku",
                usuario1.descripcion,
                usuario1.email,
                usuario1.celular,
                usuario1.ciudad,
                usuario1.tipoUsuario,
                usuario1.fotoPerfil
            ))

        mockMvc.perform(MockMvcRequestBuilders.patch("/v1/usuario/1")
            .contentType(MediaType.APPLICATION_JSON)
            .content(serialized)
            .accept(MediaType.APPLICATION_JSON)
        ).andExpect(MockMvcResultMatchers.status().isOk)


        //Valida nuevamente si el nombre cambio
        val usuarioModificado = usuarioRepository.findById(1L).get()
        assertEquals("Hatsune Miku", usuarioModificado.nombre)
    }
     */
}