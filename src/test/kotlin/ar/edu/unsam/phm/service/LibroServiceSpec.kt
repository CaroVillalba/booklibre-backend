package ar.edu.unsam.phm.service

import ar.edu.unsam.phm.domain.*
import ar.edu.unsam.phm.dto.FiltroLibroDTO
import ar.edu.unsam.phm.exception.BusinessException
import ar.edu.unsam.phm.exception.ElementDoesNotExistException
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.shouldBe
import io.mockk.*
import java.time.LocalDate

class LibroServiceSpec : DescribeSpec({

    // Mocks de las dependencias
    val libroRepo = mockk<LibroRepository>(relaxed = true)
    val reservaService = mockk<ReservaService>()
    val usuarioService = mockk<UsuarioService>()

    // El servicio bajo test
    val libroService = LibroService(libroRepo, reservaService, usuarioService)

    describe("Tests de LibroService") {

        describe("Validaciones al crear/actualizar") {

            it("Debe fallar si el título está en blanco") {
                val libroInvalido = LibroComun("", "", "Autor", Genero.DRAMA, "Autor", 100, "1234567890123", Idioma.ESPANOL, "Ed", LocalDate.now(), EstadoLibro.BUENO)

                val ex = shouldThrow<BusinessException> {
                    libroService.crearLibro(libroInvalido)
                }
                ex.message shouldBe "El título es obligatorio"
            }

            it("Debe fallar si el ISBN no tiene 13 dígitos numéricos") {
                val libroConIsbnCorto = LibroComun("", "Titulo", "Desc", Genero.DRAMA, "Autor", 100, "123", Idioma.ESPANOL, "Ed", LocalDate.now(), EstadoLibro.BUENO)

                shouldThrow<BusinessException> {
                    libroService.crearLibro(libroConIsbnCorto)
                }.message shouldBe "El ISBN13 debe tener exactamente 13 dígitos numéricos"
            }

            it("Debe fallar si ya existe otro libro con el mismo ISBN") {
                val isbnRepetido = "1111111111111"
                val libroNuevo = LibroComun("https://alsdkf.jpg", "Nuevo", "", Genero.DRAMA, "A", 100, isbnRepetido, Idioma.ESPANOL, "E", LocalDate.now(), EstadoLibro.BUENO)
                libroNuevo.id = 2

                val libroExistente = LibroComun("https://alsdkf.jpg", "Viejo", "", Genero.DRAMA, "A", 100, isbnRepetido, Idioma.ESPANOL, "E", LocalDate.now(), EstadoLibro.BUENO)
                libroExistente.id = 1

                // Mockeamos que el repo devuelva una lista que contiene el ISBN repetido
                every { libroRepo.getAll() } returns listOf(libroExistente)

                shouldThrow<BusinessException> {
                    libroService.crearLibro(libroNuevo)
                }.message shouldBe "Ya existe un libro con el ISBN $isbnRepetido"
            }
        }

        describe("Eliminación de libros") {

            it("No se puede eliminar un libro que no está disponible hoy (está prestado)") {
                val libroPrestado = mockk<LibroComun>()
                every { libroRepo.getById(1) } returns libroPrestado
                every { libroPrestado.estaDisponibleHoy() } returns false

                shouldThrow<BusinessException> {
                    libroService.eliminarLibro(1)
                }.message shouldBe "No se puede eliminar el libro porque actualmente está prestado"
            }

            it("No se puede eliminar un libro que tiene reservas futuras") {
                val libroConReservas = mockk<LibroComun>()
                every { libroRepo.getById(1) } returns libroConReservas
                every { libroConReservas.estaDisponibleHoy() } returns true
                every { libroConReservas.tieneReservasFuturas() } returns true

                shouldThrow<BusinessException> {
                    libroService.eliminarLibro(1)
                }.message shouldBe "No se puede eliminar el libro porque tiene reservas futuras"
            }

            it("Si el libro existe y no tiene impedimentos, se elimina correctamente") {
                val libroLibre = LibroComun("", "T", "", Genero.DRAMA, "A", 100, "1234567890123", Idioma.ESPANOL, "E", LocalDate.now(), EstadoLibro.BUENO)
                libroLibre.id = 1

                every { libroRepo.getById(1) } returns libroLibre
                // No tiene reservas ni está prestado por defecto en la clase

                libroService.eliminarLibro(1)

                // Verificamos que se llamó al delete del repositorio
                verify(exactly = 1) { libroRepo.delete(libroLibre) }
            }
        }

        describe("Búsqueda por ID") {
            it("Lanza ElementDoesNotExistException si el libro no existe en el repo") {
                every { libroRepo.getById(99) } returns null

                shouldThrow<ElementDoesNotExistException> {
                    libroService.obtenerActivoPorId(99)
                }.message shouldBe "Libro 99 no encontrado"
            }
        }

        describe("Lógica de Paginación") {
            // Este test prueba la función privada 'paginarLibros' indirectamente
            // a través de un flujo controlado
            it("Debe devolver una página vacía si el índice de página está fuera de rango") {
                val lector = Usuario("U", "", "", "", "", TipoUsuario.LECTOR, 0, null)
                every { usuarioService.getUsuarioPorId(any()) } returns lector

                // Forzamos que el repo devuelva una lista vacía
                every { libroRepo.searchFiltered(
                    any(),
                    any(),
                    any(),
                    any(),
                    any(),
                    //TODO
                    //any(), any()
                 ) } returns emptyList()

                val filtros = FiltroLibroDTO(page = 10, size = 5, desde = LocalDate.now(), hasta = LocalDate.now().plusDays(1)) // Página 10 de algo vacío
                val resultado = libroService.buscarLibrosPaginados(filtros, 1)

                resultado.content shouldBe emptyList()
                resultado.totalElements shouldBe 0
                resultado.totalPages shouldBe 0
            }
        }
    }
})