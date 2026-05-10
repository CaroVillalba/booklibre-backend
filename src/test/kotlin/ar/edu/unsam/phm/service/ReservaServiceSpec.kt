package ar.edu.unsam.phm.service

import ar.edu.unsam.phm.domain.*
import ar.edu.unsam.phm.dto.ReservaDTO
import ar.edu.unsam.phm.exception.BusinessException
import ar.edu.unsam.phm.repository.LibroRepository
import ar.edu.unsam.phm.repository.ReservaRepository
import ar.edu.unsam.phm.repository.UsuarioRepository
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.DescribeSpec
import io.mockk.*
import java.lang.reflect.Field
import java.time.LocalDate
import java.util.*

class ReservaServiceSpec : DescribeSpec({

    val reservaRepo = mockk<ReservaRepository>()
    val usuarioRepo = mockk<UsuarioRepository>()
    val libroRepo = mockk<LibroRepository>()

    val reservaService = ReservaService(reservaRepo, usuarioRepo, libroRepo)

    fun inject(name: String, value: Any) {
        val field: Field = reservaService.javaClass.getDeclaredField(name)
        field.isAccessible = true
        field.set(reservaService, value)
    }

    beforeTest {
        clearMocks(reservaRepo, usuarioRepo, libroRepo)

        inject("reservaRepository", reservaRepo)
        inject("usuarioRepository", usuarioRepo)
        inject("libroRepository", libroRepo)
    }

    describe("Creación de Reservas") {

        it("Debe fallar si el libro no está disponible") {
            val lector = mockk<Usuario>(relaxed = true)
            val libro = mockk<Libro>(relaxed = true)

            val dto = ReservaDTO(1, 1, 1, LocalDate.now(), LocalDate.now().plusDays(1))

            every { usuarioRepo.findById(1) } returns Optional.of(lector)
            every { libroRepo.findByIdAndActivoTrue(1) } returns Optional.of(libro)

            every {
                reservaRepo.existsByLibroIdAndFechaDesdeLessThanEqualAndFechaHastaGreaterThanEqual(
                    any(), any(), any()
                )
            } returns true // existe conflicto

            shouldThrow<BusinessException> {
                reservaService.crearReserva(dto)
            }
        }

        it("Debe fallar si las fechas son inválidas") {
            val hoy = LocalDate.now()

            val dto = ReservaDTO(1, 1, 1, hoy.plusDays(1), hoy)

            every { usuarioRepo.findById(any()) } returns Optional.of(mockk(relaxed = true))
            every { libroRepo.findByIdAndActivoTrue(any()) } returns Optional.of(mockk(relaxed = true))

            every {
                reservaRepo.existsByLibroIdAndFechaDesdeLessThanEqualAndFechaHastaGreaterThanEqual(
                    any(), any(), any()
                )
            } returns false

            shouldThrow<BusinessException> {
                reservaService.crearReserva(dto)
            }
        }

        it("Si todo es válido, guarda la reserva") {
            val lector = Usuario(
                "Juan", "", "mail@test.com", "", "",
                TipoUsuario.LECTOR, 0, null, _password = "1234"
            ).apply { id = 1 }

            val duenio = Usuario(
                "Carlos", "", "carlos@test.com", "", "",
                TipoUsuario.PUBLICADOR, 100, null, _password = "1234"
            ).apply { id = 2 }

            val libro = LibroComun(
                "", "Libro", "", Genero.DRAMA, "Autor", 100,
                "1234567890123", Idioma.ESPANOL, "Ed",
                LocalDate.now(), EstadoLibro.BUENO, duenio = duenio
            )

            val dto = ReservaDTO(
                1, 1, 1,
                LocalDate.now(),
                LocalDate.now().plusDays(2)
            )

            every { usuarioRepo.findById(1) } returns Optional.of(lector)
            every { libroRepo.findByIdAndActivoTrue(1) } returns Optional.of(libro)

            every {
                reservaRepo.existsByLibroIdAndFechaDesdeLessThanEqualAndFechaHastaGreaterThanEqual(
                    any(), any(), any()
                )
            } returns false

            every { reservaRepo.save(any()) } answers { firstArg() }
            every { usuarioRepo.save(any()) } answers { firstArg() }

            reservaService.crearReserva(dto)

            verify { reservaRepo.save(any()) }
            verify { usuarioRepo.save(any()) }
        }
    }

    describe("Reseñas") {

        it("Debe fallar si el usuario no es el lector") {
            val lector = mockk<Usuario> { every { id } returns 1 }
            val reserva = mockk<Reserva> {
                every { this@mockk.lector } returns lector
            }

            every { reservaRepo.findByIdWithLibroAndReservas(100) } returns Optional.of(reserva)
            every { usuarioRepo.findById(2) } returns Optional.of(mockk())

            shouldThrow<BusinessException> {
                reservaService.agregarResenia(100, 5.0, "Hacker", 2)
            }
        }

        it("Debe fallar si la reserva no está finalizada") {
            val lector = mockk<Usuario> { every { id } returns 1 }

            val reserva = Reserva(
                lector,
                mockk(),
                LocalDate.now(),
                LocalDate.now() // activa
            )

            every { reservaRepo.findByIdWithLibroAndReservas(1) } returns Optional.of(reserva)
            every { usuarioRepo.findById(1) } returns Optional.of(lector)

            shouldThrow<BusinessException> {
                reservaService.agregarResenia(1, 4.0, "Todavía lo tengo", 1)
            }
        }
    }
})