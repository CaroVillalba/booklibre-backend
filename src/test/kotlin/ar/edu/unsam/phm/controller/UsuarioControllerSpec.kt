package ar.edu.unsam.phm.controller

import ar.edu.unsam.phm.domain.TipoUsuario
import ar.edu.unsam.phm.domain.Usuario
import ar.edu.unsam.phm.dto.*
import ar.edu.unsam.phm.service.LibroService
import ar.edu.unsam.phm.service.UsuarioService
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.shouldBe
import io.mockk.*
import org.springframework.http.HttpStatus
import java.time.LocalDate

class UsuarioControllerSpec : DescribeSpec({

    // Mocks de los servicios que utiliza el controlador
    val usuarioService = mockk<UsuarioService>()
    val libroService = mockk<LibroService>()

    // Instancia del controlador bajo test
    val usuarioController = UsuarioController(usuarioService, libroService)

    describe("Tests de UsuarioController") {

        describe("Obtención de usuarios") {

            it("getUsuarios debe retornar una lista de UsuarioDTO y status 200") {
                // Preparamos un mock de usuario para que el mapper no falle
                val usuarioMock = mockk<Usuario>(relaxed = true)
                every { usuarioService.getUsuarios() } returns listOf(usuarioMock)

                val respuesta = usuarioController.getUsuarios()

                respuesta.statusCode shouldBe HttpStatus.OK
                respuesta.body?.size shouldBe 1
                verify(exactly = 1) { usuarioService.getUsuarios() }
            }

            it("getUsuarioPorId debe retornar el DTO del usuario específico") {
                val usuarioMock = mockk<Usuario>(relaxed = true)
                val idBuscado = 1
                every { usuarioService.getUsuarioPorId(idBuscado) } returns usuarioMock

                val respuesta = usuarioController.getUsuarioPorId(idBuscado)

                respuesta.statusCode shouldBe HttpStatus.OK
                // Verificamos que se llamó al servicio con el ID correcto
                verify { usuarioService.getUsuarioPorId(idBuscado) }
            }
        }

        describe("Actualización y Estadísticas") {

            it("actualizarUsuario debe delegar al servicio y retornar el DTO actualizado") {
                val id = 1
                val dtoActualizacion = UsuarioActualizacionDTO("Juan Perez", "Me gustan los libros", "juan@test.com", "1128549320", "La Matanza",
                    TipoUsuario.LECTOR, "https://asafg.png"
                )
                val dtoRetorno = UsuarioDTO(1,"Juan Perez", "Me gustan los libros", "juan@test.com", "1128549320", "La Matanza",
                    TipoUsuario.LECTOR, 2000, "https://asafg.png", LocalDate.now().minusYears(3))

                every { usuarioService.actualizarUsuario(id, dtoActualizacion) } returns dtoRetorno

                val respuesta = usuarioController.actualizarUsuario(id, dtoActualizacion)

                respuesta.statusCode shouldBe HttpStatus.OK
                respuesta.body?.nombre shouldBe "Juan Perez"
            }

            it("getEstadisticasUsuario debe retornar los datos calculados por el servicio") {
                val id = 1
                val statsMock = UsuarioEstadisticasDTO(100,5)
                every { usuarioService.getEstadisticasUsuario(id) } returns statsMock

                val respuesta = usuarioController.getEstadisticasUsuario(id)

                respuesta.statusCode shouldBe HttpStatus.OK
                respuesta.body shouldBe statsMock
            }
        }

        describe("Libros del Dueño") {

            it("getLibrosDeDuenioPaginados debe llamar al LibroService con los parámetros de paginación") {
                val id = 1
                val pageMock = PageDTO<LibroUsuarioDTO>(content = emptyList(), totalElements = 0, totalPages = 0, size = 3, page = 0)

                // Definimos el comportamiento esperado para la llamada paginada
                every {
                    libroService.getLibrosDeDuenioPaginados(id, 0, 3, "fechaAgregado", "desc", "TODOS")
                } returns pageMock

                val respuesta = usuarioController.getLibrosDeDuenioPaginados(id, 0, 3, "fechaAgregado", "desc", "TODOS")

                respuesta.statusCode shouldBe HttpStatus.OK
                respuesta.body shouldBe pageMock
                verify { libroService.getLibrosDeDuenioPaginados(id, 0, 3, any(), any(), any()) }
            }
        }
    }
})