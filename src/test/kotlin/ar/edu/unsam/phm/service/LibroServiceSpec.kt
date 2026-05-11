package ar.edu.unsam.phm.service

import ar.edu.unsam.phm.domain.*
import ar.edu.unsam.phm.dto.FiltroLibroDTO
import ar.edu.unsam.phm.exception.BusinessException
import ar.edu.unsam.phm.exception.ElementDoesNotExistException
import ar.edu.unsam.phm.repository.LibroRepository
import ar.edu.unsam.phm.repository.ReservaRepository
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.shouldBe
import io.mockk.*
import org.springframework.data.domain.PageImpl
import java.lang.reflect.Field
import java.time.LocalDate
import java.util.*

class LibroServiceSpec : DescribeSpec({

    val libroRepo = mockk<LibroRepository>()
    val reservaService = mockk<ReservaService>()
    val usuarioService = mockk<UsuarioService>()
    val reservaRepository = mockk<ReservaRepository>()

    val libroService = LibroService()

    fun inject(fieldName: String, value: Any) {
        val field: Field = libroService.javaClass.getDeclaredField(fieldName)
        field.isAccessible = true
        field.set(libroService, value)
    }

    beforeTest {
        clearMocks(libroRepo, reservaService, usuarioService, reservaRepository)

        inject("libroRepository", libroRepo)
        inject("reservaService", reservaService)
        inject("usuarioService", usuarioService)
        inject("reservaRepository", reservaRepository)

        every { reservaRepository.countReservasTotales(any()) } returns listOf(arrayOf(1L, 0L))
    }

    describe("Validaciones al crear") {

        it("Debe fallar si el título está en blanco") {
            val libro = LibroComun("", "", "Desc", Genero.DRAMA, "Autor", 100,
                "1234567890123", Idioma.ESPANOL, "Ed", LocalDate.now(), EstadoLibro.BUENO)

            shouldThrow<BusinessException> {
                libroService.crearLibro(libro, 1)
            }.message shouldBe "El título es obligatorio"
        }

        it("Debe fallar si el ISBN no tiene 13 dígitos") {
            val libro = LibroComun("", "Titulo", "Desc", Genero.DRAMA, "Autor", 100,
                "123", Idioma.ESPANOL, "Ed", LocalDate.now(), EstadoLibro.BUENO)

            shouldThrow<BusinessException> {
                libroService.crearLibro(libro, 1)
            }.message shouldBe "El ISBN13 debe tener exactamente 13 dígitos numéricos"
        }

        it("Debe fallar si ya existe otro libro con el mismo ISBN") {
            val isbn = "1111111111111"

            val existente = LibroComun("", "Viejo", "", Genero.DRAMA, "A", 100,
                isbn, Idioma.ESPANOL, "E", LocalDate.now(), EstadoLibro.BUENO)

            every { libroRepo.findAll() } returns listOf(existente)

            val nuevo = LibroComun("", "Nuevo", "", Genero.DRAMA, "A", 100,
                isbn, Idioma.ESPANOL, "E", LocalDate.now(), EstadoLibro.BUENO)

            shouldThrow<BusinessException> {
                libroService.crearLibro(nuevo, 1)
            }
        }
    }

    describe("Eliminación") {

        it("No se puede eliminar si está prestado") {
            val libro = spyk(
                LibroComun(
                    "img", "Titulo", "Desc", Genero.DRAMA, "Autor", 100,
                    "1234567890123", Idioma.ESPANOL, "Ed", LocalDate.now(), EstadoLibro.BUENO
                )
            )

            every { libro.estaDisponibleHoy() } returns false
            every { libroRepo.findByIdAndActivoTrue(1) } returns Optional.of(libro)

            shouldThrow<BusinessException> {
                libroService.eliminarLibro(1)
            }
        }

        it("No se puede eliminar si tiene reservas futuras") {
            val libro = spyk(
                LibroComun(
                    "img", "Titulo", "Desc", Genero.DRAMA, "Autor", 100,
                    "1234567890123", Idioma.ESPANOL, "Ed", LocalDate.now(), EstadoLibro.BUENO
                )
            )

            every { libro.estaDisponibleHoy() } returns true
            every { libro.tieneReservasFuturas() } returns true
            every { libroRepo.findByIdAndActivoTrue(1) } returns Optional.of(libro)

            shouldThrow<BusinessException> {
                libroService.eliminarLibro(1)
            }
        }

        it("Se elimina correctamente si no hay restricciones") {
            val libro = spyk(
                LibroComun(
                    "img", "Titulo", "Desc", Genero.DRAMA, "Autor", 100,
                    "1234567890123", Idioma.ESPANOL, "Ed", LocalDate.now(), EstadoLibro.BUENO
                )
            )

            every { libro.estaDisponibleHoy() } returns true
            every { libro.tieneReservasFuturas() } returns false
            every { libroRepo.findByIdAndActivoTrue(1) } returns Optional.of(libro)
            every { libroRepo.delete(any()) } just Runs

            libroService.eliminarLibro(1)

            libro.activo shouldBe false

            verify(exactly = 0) { libroRepo.delete(any()) }
        }
    }

    describe("Búsqueda por ID") {

        it("Lanza excepción si no existe") {
            every { libroRepo.findByIdAndActivoTrue(99) } returns Optional.empty()

            shouldThrow<ElementDoesNotExistException> {
                libroService.obtenerActivoPorId(99)
            }
        }
    }

    describe("Paginación") {

        it("Devuelve página vacía si no hay resultados") {
            val lector = Usuario("U", "", "", "", "", TipoUsuario.LECTOR, 0, null, _password = "1234")

            every { usuarioService.getUsuarioPorId(any()) } returns lector

            every {
                libroRepo.searchPagedAndOrdered(
                    any(), any(), any(), any(), any(),
                    any(), any(), any(), any()
                )
            } returns PageImpl(emptyList())

            val filtros = FiltroLibroDTO(
                page = 10,
                size = 5,
                desde = LocalDate.now(),
                hasta = LocalDate.now().plusDays(1)
            )

            val result = libroService.buscarLibrosPaginados(filtros, 1L)

            result.content shouldBe emptyList()
            result.totalElements shouldBe 0
        }
    }
})