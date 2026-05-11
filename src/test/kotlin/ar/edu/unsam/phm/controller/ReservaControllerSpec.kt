package ar.edu.unsam.phm.controller

import ar.edu.unsam.phm.dto.PageDTO
import ar.edu.unsam.phm.dto.PrestamoDTO
import ar.edu.unsam.phm.dto.ReservaDTO
import ar.edu.unsam.phm.dto.FiltroPrestamosDTO
import ar.edu.unsam.phm.service.ReservaService
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.shouldBe
import io.mockk.*
import java.time.LocalDate

class ReservaControllerSpec : DescribeSpec({

    val reservaService = mockk<ReservaService>()
    val controller = ReservaController(reservaService)

    describe("ReservaController") {

        it("realizarReserva debe llamar al servicio con el DTO") {
            val dto = ReservaDTO(
                id = 1,
                idLibro = 1,
                idLector = 2,
                fechaDesde = LocalDate.of(2023, 1, 1),
                fechaHasta = LocalDate.of(2023, 1, 5)
            )

            every { reservaService.crearReserva(dto) } just Runs

            controller.realizarReserva(dto)

            verify { reservaService.crearReserva(dto) }
        }

        it("misPrestamos debe retornar PageDTO con los filtros correctos") {
            val userId = 1L

            val expectedPage = PageDTO<PrestamoDTO>(
                content = emptyList(),
                totalElements = 0,
                totalPages = 0,
                size = 4,
                page = 0
            )

            every {
                reservaService.misPrestamos(
                    userId,
                    any<FiltroPrestamosDTO>()
                )
            } returns expectedPage

            val result = controller.misPrestamos(
                usuarioId = userId,
                busqueda = "",
                tipo = "PRESTADOS_A_MI",
                page = 0,
                size = 4,
                sortBy = "fechaDesde",
                direction = "desc"
            )

            result shouldBe expectedPage

            verify {
                reservaService.misPrestamos(
                    userId,
                    match {
                        it.busqueda == null &&
                                it.tipo == "PRESTADOS_A_MI" &&
                                it.page == 0 &&
                                it.size == 4 &&
                                it.sortBy == "fechaDesde" &&
                                it.direction == "desc"
                    }
                )
            }
        }
    }
})