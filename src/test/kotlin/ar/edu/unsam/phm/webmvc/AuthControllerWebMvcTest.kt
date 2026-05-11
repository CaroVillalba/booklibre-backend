package ar.edu.unsam.phm.webmvc

import ar.edu.unsam.phm.controller.AuthController
import ar.edu.unsam.phm.dto.LoginUserDTO
import ar.edu.unsam.phm.dto.TokenResponseDTO
import ar.edu.unsam.phm.exception.UserNotFoundException
import ar.edu.unsam.phm.service.AuthService
import com.fasterxml.jackson.databind.ObjectMapper
import org.mockito.Mockito
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.boot.test.mock.mockito.MockBean
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders
import org.springframework.test.web.servlet.result.MockMvcResultMatchers
import kotlin.test.Test
import org.springframework.context.annotation.ComponentScan
import org.springframework.context.annotation.FilterType
import ar.edu.unsam.phm.security.JWTAuthenticationFilter
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc


@WebMvcTest(
    controllers=[AuthController::class],
    excludeFilters = [ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = [JWTAuthenticationFilter::class])])
@AutoConfigureMockMvc(addFilters = false)
class AuthControllerWebMvcTest {
    @MockBean lateinit var authService: AuthService
    @Autowired lateinit var mockMvc: MockMvc

    val objectMapper = ObjectMapper()

    @Test
    fun `Test logueo a usuario inexistente`() {
        val loginReqNonExistent = LoginUserDTO("nonexistent@gmail.com", "123", false)

        //Si intenta logear a un usuario que no existe, debe tirar 404
        Mockito.`when`(authService.login(loginReqNonExistent)).thenAnswer {
            throw UserNotFoundException("El correo electrónico o la contraseña son incorrectos.")}
        mockMvc.perform(MockMvcRequestBuilders.post("/v1/auth/login")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(loginReqNonExistent))
            .accept(MediaType.APPLICATION_JSON))
            .andExpect(MockMvcResultMatchers.status().isNotFound) // Credenciales invalidas
    }

    @Test
    fun `Test logueo a usuario existente`() {
        //Si intenta logear a uno que si existe le da un jwt y un refresh
        val loginReqExistent = LoginUserDTO("existo@gmail.com","123", false)
        val tokenResponse = TokenResponseDTO("abc123", "abc123")
        Mockito.`when`(authService.login(loginReqExistent)).thenReturn(tokenResponse)
        mockMvc.perform(MockMvcRequestBuilders.post("/v1/auth/login")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(loginReqExistent))
            .accept(MediaType.APPLICATION_JSON))
            .andExpect(MockMvcResultMatchers.status().isOk)
            .andExpect(MockMvcResultMatchers.content().json(objectMapper.writeValueAsString(tokenResponse)))
    }
}