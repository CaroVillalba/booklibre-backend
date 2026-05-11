package ar.edu.unsam.phm.webmvc

import ar.edu.unsam.phm.controller.AuthController
import ar.edu.unsam.phm.domain.TipoUsuario
import ar.edu.unsam.phm.domain.Usuario
import ar.edu.unsam.phm.exception.UserNotFoundException
import ar.edu.unsam.phm.security.JWTAuthenticationFilter
import ar.edu.unsam.phm.service.AuthService
import ar.edu.unsam.phm.service.UsuarioService
import com.fasterxml.jackson.databind.ObjectMapper
import org.junit.jupiter.api.Test
import org.mockito.Mockito
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.boot.test.mock.mockito.MockBean
import org.springframework.context.annotation.ComponentScan
import org.springframework.context.annotation.FilterType
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders
import org.springframework.test.web.servlet.result.MockMvcResultMatchers
import java.time.LocalDate
import ar.edu.unsam.phm.controller.UsuarioController
import ar.edu.unsam.phm.domain.Libro
import ar.edu.unsam.phm.service.LibroService

@WebMvcTest(
    controllers=[UsuarioController::class],
    excludeFilters = [ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = [JWTAuthenticationFilter::class])])
@AutoConfigureMockMvc(addFilters = false)
class UsuarioControllerWebMvcTest {

    @MockBean lateinit var usuarioService: UsuarioService
    @MockBean lateinit var libroService: LibroService
    @Autowired lateinit var mockMvc: MockMvc

    val objectMapper = ObjectMapper()

    @Test
    fun `Obtener usuarios test`() {
        Mockito.`when`(usuarioService.getUsuarios()).thenReturn(
            mutableListOf(
                Usuario("u1", "desc1", "u1@protonmail.com","1",
                    "c1", TipoUsuario.LECTOR,123,"a",
                    LocalDate.of(2001,9,11),"peakComedy"),
                Usuario("u2","desc2", "u2@protonmail.com","2",
                    "c2", TipoUsuario.PUBLICADOR,456,"b",
                    LocalDate.of(1945,8,6),"peakComedy2")
            ) //Dos usuarios de testeo para testear
        )
        mockMvc.perform(MockMvcRequestBuilders.get("/v1/usuario"))
            .andExpect(MockMvcResultMatchers.status().isOk())
            .andExpect(MockMvcResultMatchers.content().json("[{\"id\":null,\"nombre\":\"u1\",\"descripcion\":\"desc1\",\"email\":\"u1@protonmail.com\",\"celular\":\"1\",\"ciudad\":\"c1\",\"tipoUsuario\":\"LECTOR\",\"biblioKarmas\":123,\"fotoPerfil\":\"a\",\"fechaRegistro\":\"2001-09-11\"},{\"id\":null,\"nombre\":\"u2\",\"descripcion\":\"desc2\",\"email\":\"u2@protonmail.com\",\"celular\":\"2\",\"ciudad\":\"c2\",\"tipoUsuario\":\"PUBLICADOR\",\"biblioKarmas\":456,\"fotoPerfil\":\"b\",\"fechaRegistro\":\"1945-08-06\"}]"))
    }

    @Test
    fun `Obtencion usuario inexistente debe retornar 404`() {
        Mockito.`when`(usuarioService.getPerfilUsuario(0))
            .thenAnswer {throw UserNotFoundException("Usuario 0 no encontrado")}
        mockMvc.perform(MockMvcRequestBuilders.get("/v1/usuario/0"))
            .andExpect(MockMvcResultMatchers.status().isNotFound())
    }
}