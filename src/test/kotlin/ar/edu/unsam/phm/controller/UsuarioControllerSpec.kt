package ar.edu.unsam.phm.controller

import ar.edu.unsam.phm.domain.LibroComun
import ar.edu.unsam.phm.domain.TipoUsuario
import ar.edu.unsam.phm.domain.Usuario
import ar.edu.unsam.phm.dto.*
import ar.edu.unsam.phm.mapper.LibroMapper
import ar.edu.unsam.phm.service.LibroService
import ar.edu.unsam.phm.service.UsuarioService
import ar.edu.unsam.phm.service.helpers.BibliokarmaCalculator
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.shouldBe
import io.mockk.*
import org.springframework.http.HttpStatus
import java.lang.reflect.Field
import java.time.LocalDate

class UsuarioControllerSpec : DescribeSpec({

    val usuarioService = mockk<UsuarioService>()
    val libroService = mockk<LibroService>()

    val libroController = LibroController()

    fun inject(fieldName: String, value: Any) {
        val field: Field = libroController.javaClass.getDeclaredField(fieldName)
        field.isAccessible = true
        field.set(libroController, value)
    }

    beforeTest {
        inject("libroService", libroService)
        inject("usuarioService", usuarioService)
    }

    afterTest {
        unmockkObject(BibliokarmaCalculator)
    }

    val usuarioController = UsuarioController(usuarioService, libroService)

    describe("Tests de UsuarioController") {

        describe("Obtención de usuarios") {

            it("getUsuarios debe retornar una lista de UsuarioDTO y status 200") {
                val usuarioMock = mockk<Usuario>(relaxed = true)
                every { usuarioService.getUsuarios() } returns listOf(usuarioMock)

                val respuesta = usuarioController.getUsuarios()

                respuesta.statusCode shouldBe HttpStatus.OK
                respuesta.body?.size shouldBe 1
                verify(exactly = 1) { usuarioService.getUsuarios() }
            }

            it("getUsuarioPorId debe retornar el DTO del usuario específico") {
                val idBuscado = 1L

                val perfilMock = PerfilUsuarioDTO(
                    id = idBuscado,
                    nombre = "Juan",
                    email = "juan@test.com",
                    tipoUsuario = TipoUsuario.LECTOR,
                    biblioKarmas = 100,
                    fotoPerfil = "url",
                    descripcion = "Soy un lector",
                    celular = "1234567890",
                    ciudad = "Ciudad",
                    fechaRegistro = LocalDate.now().minusYears(3),
                    librosPrestados = 3L,
                    librosLeidos = 4L
                )

                every { usuarioService.getPerfilUsuario(idBuscado) } returns perfilMock

                val respuesta = usuarioController.getUsuarioPorId(idBuscado)

                respuesta.statusCode shouldBe HttpStatus.OK
                respuesta.body shouldBe perfilMock

                verify { usuarioService.getPerfilUsuario(idBuscado) }
            }
        }

        describe("Actualización y Estadísticas") {

            it("actualizarUsuario debe delegar al servicio y retornar el DTO actualizado") {
                val id = 1L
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
        }

        describe("Libros del Dueño") {

            it("getLibrosDeDuenioPaginados debe llamar al LibroService con los parámetros de paginación") {
                val id = 1L
                val pageMock = PageDTO<LibroUsuarioDTO>(content = emptyList(), totalElements = 0, totalPages = 0, size = 3, page = 0)

                every {
                    libroService.getLibrosDeDuenioPaginados(id, 0, 3, "fechaAgregado", "desc", "TODOS")
                } returns pageMock

                val respuesta = usuarioController.getLibrosDeDuenioPaginados(id, 0, 3, "fechaAgregado", "desc", "TODOS")

                verify {
                    libroService.getLibrosDeDuenioPaginados(id, 0, 3, "fechaAgregado", "desc", "TODOS")
                }

                respuesta.statusCode shouldBe HttpStatus.OK
                respuesta.body shouldBe pageMock
            }
        }
    }

    describe("Tests de Detalle de Libro (Bibliokarma)") {

        it("obtenerPorId debe calcular el bibliokarma correctamente incluso si las fechas son null") {
            // Arrange
            val idLibro = 28L
            val idUsuario = 1L

            // Lector con < 1000 bibliokarmas (usa factor 5)
            val usuarioMock = mockk<Usuario>(relaxed = true) {
                every { id } returns idUsuario
                every { biblioKarmas } returns 500
            }

            // Libro común de 100 páginas
            val libroMock = mockk<LibroComun>(relaxed = true) {
                every { id } returns idLibro
                every { cantidadPaginas } returns 100
                every { reservas } returns mutableListOf()
            }

            every { libroService.obtenerActivoPorId(idLibro) } returns libroMock
            every { usuarioService.getUsuarioPorId(idUsuario) } returns usuarioMock

            val dtoBase = LibroDTO(
                id = idLibro,
                titulo = "Test",
                imgUrl = "https://example.com/img.jpg",
                tipo = "COLECCIONABLE",
                autor = "Autor",
                cantidadPaginas = 100,
                descripcion = "La sorprendente aventura de dos niños y un pájaro",
                genero = "DRAMA",
                rating = 4.5,
                isbn13 = "1687453298713",
                idioma = "ESPANOL",
                editorial = "Editorial",
                fechaPublicacion = LocalDate.now().minusYears(30).toString(),
                estado = "BUENO",
                duenioId = idUsuario,
                bibliokarma = 0,
                duenioNombre = "Juan"
            )
            mockkObject(LibroMapper)
            every { LibroMapper.toDTO(any()) } returns dtoBase

            val respuesta = libroController.obtenerPorId(idLibro, null, null, idUsuario)

            respuesta.id shouldBe idLibro

            respuesta.bibliokarma shouldBe 510

            unmockkObject(LibroMapper)
        }
    }
})