package ar.edu.unsam.phm.domain

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.shouldBe
import java.time.LocalDate

class ReservaSpec : DescribeSpec({

    lateinit var usuario1: Usuario
    lateinit var libro1: LibroComun
    lateinit var libro2: LibroComun
    lateinit var libro3: LibroComun
    lateinit var libro4: LibroComun
    lateinit var reserva1: Reserva
    lateinit var reserva2: Reserva
    lateinit var reserva3: Reserva
    lateinit var reserva4: Reserva

    beforeEach {
        usuario1 = Usuario(
            "John Silso",
            "Rediturro promedio",
            "johnsilso@yahoo.com",
            "12345",
            "Gaza",
            TipoUsuario.LECTOR,
            0,
            null
        )

        libro1 = LibroComun("", "1984 black mirror", "distopia cyberpunk irl elonmusk neuralink", Genero.CIENCIA_FICCION, "Juan Carlos Depresion", 50, isbn13 = "ABCDEFGHIJKLMNOPQRSTUVWXYZ", Idioma.PORTUGUES, "IVREAPANINIOVNI", LocalDate.now(), EstadoLibro.EXCELENTE, duenio = usuario1)
        libro2 = LibroComun("", "1984 black mirror", "distopia cyberpunk irl elonmusk neuralink", Genero.CIENCIA_FICCION, "Juan Carlos Depresion", 50, isbn13 = "ABCDEFGHIJKLMNOPQRSTUVWXYZ", Idioma.PORTUGUES, "IVREAPANINIOVNI", LocalDate.now(), EstadoLibro.EXCELENTE, duenio = usuario1)
        libro3 = LibroComun("", "1984 black mirror", "distopia cyberpunk irl elonmusk neuralink", Genero.CIENCIA_FICCION, "Juan Carlos Depresion", 50, isbn13 = "ABCDEFGHIJKLMNOPQRSTUVWXYZ", Idioma.PORTUGUES, "IVREAPANINIOVNI", LocalDate.now(), EstadoLibro.EXCELENTE, duenio = usuario1)
        libro4 = LibroComun("", "1984 black mirror", "distopia cyberpunk irl elonmusk neuralink", Genero.CIENCIA_FICCION, "Juan Carlos Depresion", 50, isbn13 = "ABCDEFGHIJKLMNOPQRSTUVWXYZ", Idioma.PORTUGUES, "IVREAPANINIOVNI", LocalDate.now(), EstadoLibro.EXCELENTE, duenio = usuario1)

        reserva1 = Reserva(
            usuario1,
            libro1,
            LocalDate.now().minusWeeks(2),
            LocalDate.now().plusWeeks(2)
        )

        reserva2 = Reserva(
            usuario1,
            libro2,
            LocalDate.now().minusWeeks(6),
            LocalDate.now().minusDays(15)
        )

        reserva3 = Reserva(
            usuario1,
            libro3,
            LocalDate.now().minusWeeks(20),
            LocalDate.now().plusWeeks(20)
        )

        reserva4 = Reserva(
            usuario1,
            libro4,
            LocalDate.now().minusWeeks(1),
            LocalDate.now().plusDays(1)
        )
    }

    describe("Reservas") {
        it("Validacion de rango de fecha") {
            shouldThrow <IllegalArgumentException> {
                val reservaInvalida = Reserva(usuario1, libro1, LocalDate.now(), LocalDate.now().minusWeeks(99))
            }
        }

        it("Dias de reserva") {
            reserva1.diasDeReserva() shouldBe 29
            reserva2.diasDeReserva() shouldBe 28
            reserva4.diasDeReserva() shouldBe 9
        }

        it("Check dias restantes") {
            reserva1.diasRestantes() shouldBe 14
        }

        it("Vencimiento de las reservas") {
            reserva1.estaVencida() shouldBe false
            reserva2.estaVencida() shouldBe true
        }

        it("Superposicion de reservas") {
            reserva1.seSuperpone(reserva2) shouldBe false
            reserva1.seSuperpone(reserva3) shouldBe true
        }

        it("Estan activas las reservas?") {
            reserva1.estaActiva() shouldBe true
            reserva2.estaActiva() shouldBe false
        }

        it("Estan proximas a vencer las reservas?") {
            reserva4.estaProximaAVencer() shouldBe true
            reserva1.estaProximaAVencer() shouldBe false
            reserva2.estaProximaAVencer() shouldBe false
        }
    }

})