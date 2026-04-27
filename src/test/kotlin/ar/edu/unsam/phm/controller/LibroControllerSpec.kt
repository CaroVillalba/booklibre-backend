package ar.edu.unsam.phm.controller

import ar.edu.unsam.phm.domain.*
import ar.edu.unsam.phm.dto.*
import ar.edu.unsam.phm.service.LibroService
import com.fasterxml.jackson.databind.ObjectMapper
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.shouldBe
import io.mockk.*
import org.springframework.http.HttpStatus
import java.time.LocalDate

class LibroControllerSpec : DescribeSpec({

    val libroService = mockk<LibroService>()
    val objectMapper = mockk<ObjectMapper>()
    val controller = LibroController(libroService, objectMapper)

    describe("LibroController") {

        it("buscarLibros debe delegar al servicio y devolver PageDTO") {
            val filtros = FiltroLibroDTO(desde= LocalDate.now(), hasta = LocalDate.now().plusDays(5))
            val userId = 1
            val expectedPage = PageDTO<LibroDTO>(content = emptyList(), totalElements = 0, totalPages = 0, size = 10, page = 0)

            every { libroService.buscarLibrosPaginados(filtros, userId) } returns expectedPage

            val result = controller.buscarLibros(filtros, userId)

            result shouldBe expectedPage
            verify { libroService.buscarLibrosPaginados(filtros, userId) }
        }

        it("obtenerPorId debe retornar un LibroDTO mapeado") {
            val libroId = 1
            val userId = 10
            val libroMock = mockk<LibroComun>(relaxed = true)
            val lectorMock = mockk<Usuario>(relaxed = true)

            every { libroService.obtenerActivoPorId(libroId) } returns libroMock
            every { libroService.getLectorActual(userId) } returns lectorMock
            // LibroMapper es un Object (singleton en Kotlin), por lo que mockk estático sería necesario si quisiéramos mockearlo,
            // pero aquí probamos la integración con la lógica del controller.

            val result = controller.obtenerPorId(libroId, LocalDate.now(), LocalDate.now(), userId)

            result.id shouldBe libroMock.id
        }

        it("eliminarLibro debe retornar No Content tras éxito") {
            val libroId = 5
            every { libroService.eliminarLibro(libroId) } just Runs

            val response = controller.eliminarLibro(libroId)

            response.statusCode shouldBe HttpStatus.NO_CONTENT
            verify { libroService.eliminarLibro(libroId) }
        }

        it("crearLibro debe asignar el dueño desde el servicio") {
            val libro = LibroComun("img", "Titulo", "Desc", Genero.DRAMA, "Autor", 100, "1234567890123", Idioma.ESPANOL, "Ed", LocalDate.now(), EstadoLibro.BUENO)
            val userId = 1
            val usuarioMock = mockk<Usuario>()

            every { libroService.getLectorActual(userId) } returns usuarioMock
            every { libroService.crearLibro(any()) } just Runs

            controller.crearLibro(libro, userId)

            libro.duenio shouldBe usuarioMock
            verify { libroService.crearLibro(libro) }
        }
    }
})