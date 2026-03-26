package ar.edu.unsam.phm.controller

import ar.edu.unsam.phm.dto.PrestamoDTO
import ar.edu.unsam.phm.dto.ReservaDTO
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
            val dto = ReservaDTO(id = 1,idLibro = 1, idLector = 2, LocalDate.of(2023, 1, 1), fechaHasta = LocalDate.of(2023, 1, 5))
            every { reservaService.crearReserva(dto) } just Runs

            controller.realizarReserva(dto)

            verify { reservaService.crearReserva(dto) }
        }

        it("misPrestamos debe retornar el mapa de préstamos del usuario") {
            val userId = 1
            val mockMap = mapOf("prestadosAMi" to listOf<PrestamoDTO>())
            every { reservaService.misPrestamos(userId) } returns mockMap

            val result = controller.misPrestamos(userId)

            result shouldBe mockMap
            result.containsKey("prestadosAMi") shouldBe true
        }
    }
})