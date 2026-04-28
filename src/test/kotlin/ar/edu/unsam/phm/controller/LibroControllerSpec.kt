package ar.edu.unsam.phm.controller

import ar.edu.unsam.phm.domain.*
import ar.edu.unsam.phm.dto.*
import ar.edu.unsam.phm.service.LibroService
import ar.edu.unsam.phm.service.ReservaService
import ar.edu.unsam.phm.service.UsuarioService
import ar.edu.unsam.phm.service.helpers.BibliokarmaCalculator
import com.fasterxml.jackson.databind.ObjectMapper
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.shouldBe
import io.mockk.*
import org.springframework.http.HttpStatus
import java.lang.reflect.Field
import java.time.LocalDate

class LibroControllerSpec : DescribeSpec({

    val libroService = mockk<LibroService>()
    val reservaService = mockk<ReservaService>()
    val usuarioService = mockk<UsuarioService>()
    val objectMapper = mockk<ObjectMapper>()

    val controller = LibroController()

    fun inject(fieldName: String, value: Any) {
        val field: Field = controller.javaClass.getDeclaredField(fieldName)
        field.isAccessible = true
        field.set(controller, value)
    }

    beforeTest {
        inject("libroService", libroService)
        inject("reservaService", reservaService)
        inject("usuarioService", usuarioService)
        inject("objectMapper", objectMapper)
    }

    describe("LibroController") {

        it("buscarLibros debe delegar al servicio y devolver PageDTO") {

            val filtros = FiltroLibroDTO(
                desde = LocalDate.now(),
                hasta = LocalDate.now().plusDays(5)
            )
            val userId = 1L

            val expectedPage = PageDTO<LibroDTO>(
                content = emptyList(),
                totalElements = 0,
                totalPages = 0,
                size = 10,
                page = 0
            )

            every { libroService.buscarLibrosPaginados(filtros, userId) } returns expectedPage

            val result = controller.buscarLibros(filtros, userId)

            result shouldBe expectedPage
            verify { libroService.buscarLibrosPaginados(filtros, userId) }
        }

        it("obtenerPorId debe retornar un LibroDTO mapeado") {
            val libroId = 1L
            val userId = 10L

            val libroMock = mockk<LibroComun>(relaxed = true)
            val usuarioMock = mockk<Usuario>(relaxed = true)

            every { libroService.obtenerActivoPorId(libroId) } returns libroMock
            every { usuarioService.getUsuarioPorId(userId) } returns usuarioMock

            // Evitamos lógica pesada
            mockkObject(BibliokarmaCalculator)
            every {
                BibliokarmaCalculator.calcular(any(), any(), any(), any(), any())
            } returns 10

            val result = controller.obtenerPorId(
                libroId,
                LocalDate.now(),
                LocalDate.now(),
                userId
            )

            result.id shouldBe libroMock.id
        }

        it("eliminarLibro debe retornar No Content tras éxito") {
            val libroId = 5L
            every { libroService.eliminarLibro(libroId) } just Runs

            val response = controller.eliminarLibro(libroId)

            response.statusCode shouldBe HttpStatus.NO_CONTENT
            verify { libroService.eliminarLibro(libroId) }
        }

        it("crearLibro debe delegar en el servicio") {
            val libro = mockk<Libro>(relaxed = true)
            val userId = 1L

            every { libroService.crearLibro(libro, userId) } just Runs

            controller.crearLibro(libro, userId)

            verify { libroService.crearLibro(libro, userId) }
        }
    }
})