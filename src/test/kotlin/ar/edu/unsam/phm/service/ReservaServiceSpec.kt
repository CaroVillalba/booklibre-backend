package ar.edu.unsam.phm.service

import ar.edu.unsam.phm.domain.*
import ar.edu.unsam.phm.dto.ReservaDTO
import ar.edu.unsam.phm.exception.BusinessException
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.shouldBe
import io.mockk.*
import java.time.LocalDate

class ReservaServiceSpec : DescribeSpec({

    val reservaRepo = mockk<ReservaRepository>(relaxed = true)
    val usuarioRepo = mockk<UsuarioRepository>(relaxed = true)
    val libroRepo = mockk<LibroRepository>(relaxed = true)

    val reservaService = ReservaService(reservaRepo, usuarioRepo, libroRepo)

    beforeTest {
        clearMocks(reservaRepo, usuarioRepo, libroRepo)
    }

    describe("Creación de Reservas") {

        it("Debe fallar si el libro no está disponible en esas fechas") {
            val lector = Usuario(nombre = "Juan", biblioKarmas = 0, tipoUsuario = TipoUsuario.LECTOR, celular = "", ciudad = "", descripcion = "", email = "", fotoPerfil = null)

            val libro = LibroComun("", "Libro", "", Genero.DRAMA, "A", 100, "123", Idioma.ESPANOL, "E", LocalDate.now(), EstadoLibro.BUENO)

            val dto = ReservaDTO(1, 1, 1, LocalDate.now(), LocalDate.now().plusDays(1))

            every { usuarioRepo.getById(1) } returns lector
            every { libroRepo.getById(1) } returns libro

            every { reservaRepo.libroEstaDisponible(libro, any(), any()) } returns false

            shouldThrow<BusinessException> {
                reservaService.crearReserva(dto)
            }.message shouldBe "El libro ya no se encuentra disponible"
        }

        it("Debe fallar si las fechas son inconsistentes (Desde >= Hasta)") {
            val hoy = LocalDate.now()
            val dto = ReservaDTO(1, 1, 1, fechaDesde = hoy.plusDays(1), fechaHasta = hoy)

            val lectorMock = mockk<Usuario>(relaxed = true)
            val libroMock = mockk<Libro>(relaxed = true)

            every { reservaRepo.libroEstaDisponible(any(), any(), any()) } returns true

            // Mockeamos que existan para que llegue a la validación de fecha
            every { usuarioRepo.getById(any()) } returns lectorMock
            every { libroRepo.getById(any()) } returns libroMock

            val excepcion = shouldThrow<BusinessException> {
                reservaService.crearReserva(dto)
            }
            excepcion.message shouldBe "La fecha de recogida debe ser anterior a la fecha de la devolución"
        }

        it("Debe fallar si el libro no está disponible en esas fechas") {
            val lector = mockk<Usuario>(relaxed = true)
            val libro = mockk<Libro>(relaxed = true)
            val dto = ReservaDTO(1, 1, 1, LocalDate.now(), LocalDate.now().plusDays(1))

            every { usuarioRepo.getById(1) } returns lector
            every { libroRepo.getById(1) } returns libro
            // Simulamos que el repo dice que NO está disponible
            every { reservaRepo.libroEstaDisponible(libro, any(), any()) } returns false

            shouldThrow<BusinessException> {
                reservaService.crearReserva(dto)
            }.message shouldBe "El libro ya no se encuentra disponible"
        }

        it("Si todo es válido, debe impactar los bibliokarmas del usuario y crear la reserva") {
            // 1. ARRANGE: Objetos reales de dominio
            val lector = Usuario(
                nombre = "Juan",
                biblioKarmas = 0,
                tipoUsuario = TipoUsuario.LECTOR,
                celular = "123", ciudad = "A", descripcion = "D", email = "e@e.com", fotoPerfil = null
            )

            val libro = LibroComun(
                imgUrl = "", titulo = "Libro", descripcion = "", genero = Genero.DRAMA,
                autor = "A", cantidadPaginas = 100, isbn13 = "1234567890123",
                idioma = Idioma.ESPANOL, editorial = "E", fechaPublicacion = LocalDate.now(),
                estado = EstadoLibro.BUENO
            )

            val dto = ReservaDTO(
                id = 1,
                1,
                1,
                fechaDesde = LocalDate.now(),
                fechaHasta = LocalDate.now().plusDays(2)
            )

            every { usuarioRepo.getById(1) } returns lector
            every { libroRepo.getById(1) } returns libro
            every { reservaRepo.libroEstaDisponible(any(), any(), any()) } returns true

            reservaService.crearReserva(dto)

            lector.biblioKarmas shouldBe 515

            libro.reservas.size shouldBe 1

            verify(exactly = 1) { reservaRepo.create(any()) }
            verify(exactly = 1) { usuarioRepo.update(lector) }
        }
    }

    describe("Gestión de Reseñas") {

        it("Debe fallar si un usuario intenta reseñar una reserva que no pidió él") {
            val lectorOriginal = mockk<Usuario> { every { id } returns 1 }
            val autorIntrusoId = 2
            val reserva = mockk<Reserva>(relaxed = true) {
                every { lector } returns lectorOriginal
            }

            every { reservaRepo.getById(100) } returns reserva
            every { usuarioRepo.getById(autorIntrusoId) } returns mockk()

            shouldThrow<BusinessException> {
                reservaService.agregarReseña(100, 5.0, "Hacker", autorIntrusoId)
            }.message shouldBe "Solo el lector de la reserva puede dejar una reseña"
        }

        it("Debe delegar la validación de 'vencimiento' al objeto de dominio Reserva") {
            val lector = mockk<Usuario> { every { id } returns 1 }
            val reserva = Reserva(lector, mockk(), LocalDate.now(), LocalDate.now())
            // La reserva no está vencida hoy (es activa), por lo tanto dominio debería fallar

            every { reservaRepo.getById(1) } returns reserva
            every { usuarioRepo.getById(1) } returns lector

            shouldThrow<BusinessException> {
                reservaService.agregarReseña(1, 4.0, "Todavía lo tengo", 1)
            }.message shouldBe "Solo podés reseñar un libro ya devuelto"
        }
    }
})