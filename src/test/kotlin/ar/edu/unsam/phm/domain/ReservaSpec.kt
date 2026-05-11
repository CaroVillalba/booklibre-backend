package ar.edu.unsam.phm.domain

import ar.edu.unsam.phm.exception.BusinessException
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.shouldBe
import java.time.LocalDate

class ReservaIndependienteSpec : DescribeSpec({

    // Helpers locales para no arrastrar estado entre tests
    val hoy = LocalDate.now()
    val ayer = hoy.minusDays(1)
    val maniana = hoy.plusDays(1)

    fun crearUsuario() = Usuario("Juan", "", "", "", "", TipoUsuario.LECTOR, 0, null, _password = "1234")
    fun crearLibro() = LibroComun("", "Test", "", Genero.DRAMA, "A", 100, "1", Idioma.ESPANOL, "E", hoy, EstadoLibro.BUENO)

    describe("Tests de Duración y Fechas") {

        it("Cálculo de días de reserva: del mismo día debe contar como 1 día") {
            val reserva = Reserva(crearUsuario(), crearLibro(), hoy, hoy)
            reserva.diasDeReserva() shouldBe 1
        }

        it("Cálculo de días de reserva: de hoy a mañana debe contar como 2 días") {
            val reserva = Reserva(crearUsuario(), crearLibro(), hoy, maniana)
            reserva.diasDeReserva() shouldBe 2
        }

        it("No permite crear una reserva con fecha hasta anterior a fecha desde") {
            shouldThrow<IllegalArgumentException> {
                Reserva(crearUsuario(), crearLibro(), maniana, hoy)
            }.message shouldBe "La fecha de final de reserva no puede ser anterior a la fecha de inicio de reserva"
        }
    }

    describe("Tests de Estados de la Reserva") {

        it("Una reserva es 'activa' si hoy está dentro del rango") {
            val reserva = Reserva(crearUsuario(), crearLibro(), ayer, maniana)
            reserva.estaActiva() shouldBe true
            reserva.estaVencida() shouldBe false
            reserva.esFutura() shouldBe false
        }

        it("Una reserva es 'vencida' si la fecha hasta es anterior a hoy") {
            val haceMucho = hoy.minusDays(10)
            val hacePoco = hoy.minusDays(5)
            val reserva = Reserva(crearUsuario(), crearLibro(), haceMucho, hacePoco)

            reserva.estaVencida() shouldBe true
            reserva.estaActiva() shouldBe false
        }

        it("Una reserva es 'futura' si comienza después de hoy") {
            val reserva = Reserva(crearUsuario(), crearLibro(), maniana, maniana.plusDays(2))

            reserva.esFutura() shouldBe true
            reserva.estaActiva() shouldBe false
            reserva.estaVencida() shouldBe false
        }
    }

    describe("Tests de Superposición (Overlap)") {

        it("Detecta superposición cuando una reserva empieza antes de que termine la otra") {
            val reservaExistente = Reserva(crearUsuario(), crearLibro(), hoy, hoy.plusDays(5))

            // Caso 1: Empieza en el medio del rango
            reservaExistente.seSuperponeConRango(hoy.plusDays(3), hoy.plusDays(10)) shouldBe true

            // Caso 2: Termina justo el día que empieza la otra
            reservaExistente.seSuperponeConRango(hoy.minusDays(2), hoy) shouldBe true
        }

        it("No hay superposición si los rangos son disjuntos") {
            val reservaExistente = Reserva(crearUsuario(), crearLibro(), hoy, hoy.plusDays(5))

            // Totalmente después
            reservaExistente.seSuperponeConRango(hoy.plusDays(6), hoy.plusDays(10)) shouldBe false

            // Totalmente antes
            reservaExistente.seSuperponeConRango(hoy.minusDays(10), hoy.minusDays(1)) shouldBe false
        }
    }

    describe("Tests de Alertas y Vencimiento") {

        it("Está próxima a vencer si quedan entre 0 y 2 días") {
            val reservaCasiVencida = Reserva(crearUsuario(), crearLibro(), ayer, hoy.plusDays(2))

            reservaCasiVencida.diasRestantes() shouldBe 2
            reservaCasiVencida.estaProximaAVencer() shouldBe true
        }

        it("No está próxima a vencer si faltan muchos días") {
            val reservaLarga = Reserva(crearUsuario(), crearLibro(), hoy, hoy.plusDays(10))

            reservaLarga.estaProximaAVencer() shouldBe false
        }
    }
})