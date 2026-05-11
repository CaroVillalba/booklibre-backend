package ar.edu.unsam.phm.domain

import ar.edu.unsam.phm.exception.BusinessException
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.shouldBe
import java.time.LocalDate

class BibliotecaIndependienteSpec : DescribeSpec({

    // Helper para crear un usuario base rápido
    fun crearUsuario(karma: Int = 100) = Usuario(
        nombre = "Test", descripcion = "", email = "t@t.com", celular = "1",
        ciudad = "C", tipoUsuario = TipoUsuario.LECTOR, biblioKarmas = karma, fotoPerfil = null, _password = "1234"
    )

    // Helper para crear un libro común rápido
    fun crearLibroComun(paginas: Int = 100) = LibroComun(
        "", "T", "", Genero.DRAMA, "A", paginas, "123", Idioma.ESPANOL, "E",
        LocalDate.now(), EstadoLibro.BUENO
    )

    describe("Tests de Reserva y Bibliokarma") {

        it("Cálculo de puntos: Usuario con poco karma (<1000) recibe plus de paginas * 5") {
            val juan = crearUsuario(karma = 100)
            val libro = crearLibroComun(paginas = 100) // Plus esperado: 500

            // Reserva de 1 día (hoy a hoy): 1 * 5 = 5 puntos
            // Total: 500 + 5 = 505
            val reserva = juan.realizarReserva(libro, LocalDate.now(), LocalDate.now())

            reserva.calcularBibliokarmas() shouldBe 505
            juan.biblioKarmas shouldBe 605
        }

        it("Cálculo de puntos: Usuario con mucho karma (>=1000) recibe plus de paginas * 2") {
            val larry = crearUsuario(karma = 1000)
            val libro = crearLibroComun(paginas = 100) // Plus esperado: 200

            // Reserva de 2 días (hoy a mañana): 2 * 5 = 10 puntos
            // Total: 200 + 10 = 210
            val reserva = larry.realizarReserva(libro, LocalDate.now(), LocalDate.now().plusDays(1))

            reserva.calcularBibliokarmas() shouldBe 210
            larry.biblioKarmas shouldBe 1210
        }

        it("Plus de Libro con Dedicatoria: aumenta 10 puntos por cada reserva existente") {
            val juan = crearUsuario()
            val libroDedicado = LibroConDedicatoria(
                "", "T", "", Genero.DRAMA, "A", 100, "123", Idioma.ESPANOL, "E",
                LocalDate.now(), EstadoLibro.BUENO
            )
            // Agregamos 2 reservas previas manualmente
            libroDedicado.agregarReserva(Reserva(juan, libroDedicado, LocalDate.now(), LocalDate.now()))
            libroDedicado.agregarReserva(Reserva(juan, libroDedicado, LocalDate.now(), LocalDate.now()))

            // Plus: 200 + (10 * 2) = 220
            libroDedicado.calcularPlus(juan) shouldBe 220
        }
    }

    describe("Validaciones de Reseñas (Independientes)") {

        it("Falla al intentar reseñar una reserva que aún no venció") {
            val juan = crearUsuario()
            val libro = crearLibroComun()
            val hoy = LocalDate.now()
            val reservaActiva = Reserva(juan, libro, hoy, hoy.plusDays(1))
            val resenia = Resenia(5.0, "Muy bueno", hoy, juan)

            val ex = shouldThrow<BusinessException> {
                reservaActiva.agregarResenia(resenia)
            }
            ex.message shouldBe "Solo podés reseñar un libro ya devuelto"
        }

        it("Permite reseñar si la reserva está vencida") {
            val juan = crearUsuario()
            val libro = crearLibroComun()
            val haceMucho = LocalDate.now().minusDays(10)
            val hacePoco = LocalDate.now().minusDays(5)

            val reservaVencida = Reserva(juan, libro, haceMucho, hacePoco)
            val resenia = Resenia(4.0, "Ok", LocalDate.now(), juan)

            reservaVencida.agregarResenia(resenia)
            reservaVencida.resenia shouldBe resenia
        }
    }

    describe("Disponibilidad de Libros") {

        it("Un libro no está disponible hoy si tiene una reserva activa") {
            val juan = crearUsuario()
            val libro = crearLibroComun()
            val hoy = LocalDate.now()

            libro.estaDisponibleHoy() shouldBe true

            libro.agregarReserva(Reserva(juan, libro, hoy, hoy))

            libro.estaDisponibleHoy() shouldBe false
        }

        it("Un libro identifica correctamente si tiene reservas futuras") {
            val juan = crearUsuario()
            val libro = crearLibroComun()
            val maniana = LocalDate.now().plusDays(1)

            libro.agregarReserva(Reserva(juan, libro, maniana, maniana.plusDays(1)))

            libro.tieneReservasFuturas() shouldBe true
        }
    }
})