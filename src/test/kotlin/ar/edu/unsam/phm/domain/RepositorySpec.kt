package ar.edu.unsam.phm.domain

import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import java.time.LocalDate

class RepositorioSpec : DescribeSpec({

    // Instanciamos los repositorios
    val usuarioRepo = UsuarioRepository()
    val libroRepo = LibroRepository()
    val reservaRepo = ReservaRepository()

    // Limpiamos el estado antes de cada test para asegurar independencia
    beforeEach {
        usuarioRepo.elements.clear()
        usuarioRepo.nextId = 1
        libroRepo.elements.clear()
        libroRepo.nextId = 1
        reservaRepo.elements.clear()
        reservaRepo.nextId = 1
    }

    describe("Tests de InMemoryRepository (Genérico)") {
        it("Al crear un elemento se le asigna un ID incremental") {
            val u1 = Usuario("Juan", "", "", "1", "", TipoUsuario.LECTOR, 0, null)
            val u2 = Usuario("Pedro", "", "", "2", "", TipoUsuario.LECTOR, 0, null)

            usuarioRepo.create(u1)
            usuarioRepo.create(u2)

            u1.id shouldBe 1
            u2.id shouldBe 2
            usuarioRepo.getSize() shouldBe 2
        }

        it("Se puede recuperar un elemento por su ID") {
            val u1 = Usuario("Juan", "", "", "1", "", TipoUsuario.LECTOR, 0, null)
            usuarioRepo.create(u1)

            val recuperado = usuarioRepo.getById(1)
            recuperado?.nombre shouldBe "Juan"
        }

        it("Al borrar un elemento, el tamaño del repo disminuye") {
            val u1 = Usuario("Juan", "", "", "1", "", TipoUsuario.LECTOR, 0, null)
            usuarioRepo.create(u1)
            usuarioRepo.delete(u1)

            usuarioRepo.getSize() shouldBe 0
        }
    }

    describe("Tests específicos de UsuarioRepository") {
        it("Debe encontrar un usuario por email exacto") {
            val email = "test@unsam.edu.ar"
            usuarioRepo.create(Usuario("Pepe", "", email, "1", "", TipoUsuario.LECTOR, 0, null))

            usuarioRepo.existsByEmail(email) shouldBe true
            usuarioRepo.searchByExactEmail(email)?.nombre shouldBe "Pepe"
        }

        it("Debe buscar usuarios por nombre (case insensitive)") {
            usuarioRepo.create(Usuario("Juancito", "", "j@t.com", "1", "", TipoUsuario.LECTOR, 0, null))

            val resultados = usuarioRepo.search("JUAN")
            resultados.size shouldBe 1
            resultados.first().nombre shouldBe "Juancito"
        }
    }

    describe("Tests específicos de LibroRepository") {
        it("searchConFiltros debe filtrar por rango de páginas y género") {
            val l1 = LibroComun("", "Corto", "", Genero.DRAMA, "A", 50, "1", Idioma.ESPANOL, "E", LocalDate.now(), EstadoLibro.BUENO)
            val l2 = LibroComun("", "Largo", "", Genero.CIENCIA_FICCION, "A", 500, "2", Idioma.ESPANOL, "E", LocalDate.now(), EstadoLibro.BUENO)
            libroRepo.create(l1)
            libroRepo.create(l2)

            val filtrados = libroRepo.searchConFiltros(
                titulo = null, generos = listOf(Genero.DRAMA),
                paginasMin = 10, paginasMax = 100, isbn = null,
                prestadoPorUsuario = null, estaDisponible = { true }
            )

            filtrados.size shouldBe 1
            filtrados.first().titulo shouldBe "Corto"
        }
    }

    describe("Tests específicos de ReservaRepository") {
        it("Al crear una reserva, debe sincronizarse automáticamente en la lista del libro") {
            val u = Usuario("Lector", "", "", "1", "", TipoUsuario.LECTOR, 0, null)
            val l = LibroComun("", "Libro", "", Genero.DRAMA, "A", 100, "1", Idioma.ESPANOL, "E", LocalDate.now(), EstadoLibro.BUENO)
            libroRepo.create(l)

            val reserva = Reserva(u, l, LocalDate.now(), LocalDate.now())

            // Usamos el create del repo que tiene la lógica de sincronización
            reservaRepo.create(reserva)

            reservaRepo.getSize() shouldBe 1
            l.reservas.size shouldBe 1
            l.reservas.first() shouldBe reserva
        }

        it("Debe detectar correctamente si un usuario tiene reservas activas o futuras") {
            val u = Usuario("Lector", "", "", "1", "", TipoUsuario.LECTOR, 0, null)
            usuarioRepo.create(u)
            val l = LibroComun("", "L", "", Genero.DRAMA, "A", 1, "1", Idioma.ESPANOL, "E", LocalDate.now(), EstadoLibro.BUENO)

            val hoy = LocalDate.now()
            val reservaFutura = Reserva(u, l, hoy.plusDays(10), hoy.plusDays(15))
            reservaRepo.create(reservaFutura)

            reservaRepo.tieneReservasActivasOFuturas(u.id!!) shouldBe true
        }

        it("Debe contar correctamente las reservas recibidas por un dueño") {
            val duenio = Usuario("Duenio", "", "", "1", "", TipoUsuario.LECTOR, 0, null)
            val lector = Usuario("Lector", "", "", "2", "", TipoUsuario.LECTOR, 0, null)
            usuarioRepo.create(duenio)
            usuarioRepo.create(lector)

            val libro = LibroComun("", "L", "", Genero.DRAMA, "A", 1, "1", Idioma.ESPANOL, "E", LocalDate.now(), EstadoLibro.BUENO, duenio)

            reservaRepo.create(Reserva(lector, libro, LocalDate.now(), LocalDate.now()))
            reservaRepo.create(Reserva(lector, libro, LocalDate.now().plusDays(1), LocalDate.now().plusDays(1)))

            reservaRepo.cantidadReservasDuenio(duenio.id!!) shouldBe 2
        }
    }
})