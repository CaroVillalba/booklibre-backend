package ar.edu.unsam.phm.domain

import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.shouldBe
import java.time.LocalDate

class UsuarioIndependienteSpec : DescribeSpec({

    // Helpers locales para instanciar objetos rápidos
    fun crearLibroBase() = LibroComun(
        imgUrl = "", titulo = "Libro Test", descripcion = "", genero = Genero.DRAMA,
        autor = "Autor", cantidadPaginas = 100, isbn13 = "123", idioma = Idioma.ESPANOL,
        editorial = "E", fechaPublicacion = LocalDate.now(), estado = EstadoLibro.BUENO
    )

    fun crearUsuarioBase(karmaInicial: Int = 0) = Usuario(
        nombre = "Juan", descripcion = "Lector", email = "juan@test.com",
        celular = "123", ciudad = "BsAs", tipoUsuario = TipoUsuario.LECTOR,
        biblioKarmas = karmaInicial, fotoPerfil = null, _password = "1234"
    )

    describe("Tests de Perfil y BiblioKarmas") {

        it("Un usuario nuevo debería iniciar con los puntos indicados y sumarlos correctamente") {
            val usuario = crearUsuarioBase(karmaInicial = 100)

            usuario.sumarBibliokarmas(50)

            usuario.biblioKarmas shouldBe 150
        }

        it("El nombre y datos básicos deben persistir correctamente tras la creación") {
            val usuario = crearUsuarioBase()
            usuario.nombre shouldBe "Juan"
            usuario.tipoUsuario shouldBe TipoUsuario.LECTOR
        }
    }

    describe("Orquestación de Reservas") {

        it("Al realizar una reserva, el usuario debe sumarse los puntos correspondientes automáticamente") {
            // Arrange: Usuario con 0 karma y un libro común (plus = 100 paginas * 5 = 500)
            val usuario = crearUsuarioBase(karmaInicial = 0)
            val libro = crearLibroBase()
            val hoy = LocalDate.now()

            // Act: Reserva de 1 día (1 * 5 = 5 puntos)
            // Total puntos reserva = 500 (libro) + 5 (días) = 505
            val reservaRealizada = usuario.realizarReserva(libro, hoy, hoy)

            // Assert: El usuario ahora tiene 505 puntos
            usuario.biblioKarmas shouldBe 505
            reservaRealizada.lector shouldBe usuario
        }

        it("Al realizar una reserva, el libro debe quedar vinculado a la misma") {
            // Arrange
            val usuario = crearUsuarioBase()
            val libro = crearLibroBase()
            val hoy = LocalDate.now()

            // Act
            usuario.realizarReserva(libro, hoy, hoy)

            // Assert: El libro ahora conoce esa reserva
            libro.reservas.size shouldBe 1
            libro.estaDisponibleHoy() shouldBe false
        }
    }

    describe("Casos de Borde de Karma") {

        it("El cambio de nivel de karma (de <1000 a >1000) debe afectar a la SIGUIENTE reserva") {
            // Arrange: Usuario cerca del límite
            val usuario = crearUsuarioBase(karmaInicial = 995)
            val libro = crearLibroBase() // 100 páginas
            val hoy = LocalDate.now()

            // Act: Realiza reserva siendo "pobre" (<1000).
            // Puntos: (100 * 5) + (1 * 5) = 505.
            usuario.realizarReserva(libro, hoy, hoy)

            // Assert: Ahora es "rico" (995 + 505 = 1500)
            usuario.biblioKarmas shouldBe 1500

            // Act 2: Siguiente reserva siendo "rico".
            // Puntos: (100 * 2) + (1 * 5) = 205.
            usuario.realizarReserva(libro, hoy.plusDays(10), hoy.plusDays(10))

            usuario.biblioKarmas shouldBe 1705 // 1500 + 205
        }
    }
})