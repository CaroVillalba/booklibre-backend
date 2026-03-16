package ar.edu.unsam.phm.domain

import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.shouldBe
import java.time.LocalDate

class LibroSpec : DescribeSpec({
    describe("Calculo Bibliokarmas") {
        val usuario1 = Usuario(
            "John Silso",
            "Rediturro promedio",
            "johnsilso@yahoo.com",
            "12345",
            "Gaza",
            TipoUsuario.LECTOR,
            0,
            null
        )

        val usuario2 = Usuario(
            "Larry",
            "Se leyo todos los manga furry gentai",
            "larry@mail.com", //el mail de los años 1990 de ariel
            "12345",
            "Kiev",
            TipoUsuario.LECTOR,
            10000,
            null
        )

        val usuario3 = Usuario(
            "Larry Dos",
            "Se leyo todos los manga furry gentai MENOS UNO entonces tiene tres bibliokarma menos",
            "larry2@mail.com", //el mail de los años 1990 de ariel
            "12345",
            "Estrecho de hormuz",
            TipoUsuario.LECTOR,
            9997,
            null
        )

        val libroComun = LibroComun(
            "",
            "1984 black mirror",
            "distopia cyberpunk irl elonmusk neuralink",
            Genero.CIENCIA_FICCION,
            "Juan Carlos Depresion",
            50,
            isbn13 = "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            Idioma.PORTUGUES,
            "IVREAPANINIOVNI",
            LocalDate.now(),
            EstadoLibro.EXCELENTE,
            duenio = usuario1
        )

        val libroConDedicatoria = LibroConDedicatoria(
            "",
            "el cuento de la un mundo feliz",
            "distopia cyberpunk irl elonmusk neuralink",
            Genero.CIENCIA_FICCION,
            "Juan Carlos Depresion",
            50,
            isbn13 = "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            Idioma.PORTUGUES,
            "IVREAPANINIOVNI",
            LocalDate.now(),
            EstadoLibro.EXCELENTE,
            duenio = usuario1
        )

        val libroColeccionable = LibroColeccionable(
            "",
            "AKIRA: farenheit 2077",
            "distopia cyberpunk irl elonmusk neuralink",
            Genero.CIENCIA_FICCION,
            "Juan Carlos Depresion",
            50,
            isbn13 = "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            Idioma.PORTUGUES,
            "IVREAPANINIOVNI",
            LocalDate.now(),
            EstadoLibro.EXCELENTE,
            duenio = usuario1
        )

        it("Para el Usuario 1, el libro comun deberia tener 250 bibliokarmas (+5 del 1 dia)") {
            libroComun.calcularBiblioKarmas(1, usuario1) shouldBe 5 + 50 * 5
        }

        it("Para el Usuario 2, el libro comun deberia tener 100 bibliokarmas (+5 del 1 dia)") {
            libroComun.calcularBiblioKarmas(1, usuario2) shouldBe 5 + 50 * 2
        }

        it("Para el Usuario 1 y el Usuario 2, el libro con dedicatoria deberia tener 200 bibliokarmas (+5 del 1 dia)") {
            libroConDedicatoria.calcularBiblioKarmas(1, usuario1) shouldBe 5 + 200 + 10 * libroConDedicatoria.cantidadReservas
            libroConDedicatoria.calcularBiblioKarmas(1, usuario2) shouldBe 5 + 200 + 10 * libroConDedicatoria.cantidadReservas
        }

        it("Para el Usuario 1, el libro coleccionable deberia dar 50 pags + 0/5 bibliokarmas + 5") {
            libroColeccionable.calcularBiblioKarmas(1, usuario1) shouldBe 5 + 0 + 50
        }

        it("Para el Usuario 2, el libro coleccionable deberia dar 50 pags + 2000 bibliokarmas + 5") {
            libroColeccionable.calcularBiblioKarmas(1, usuario2) shouldBe 50 + 2000 + 5
        }

        it("Para el Usuario 3, el libro coleccionable deberia dar 50 pags + 2000 bibliokarmas + 5 REDONDEADO BIEN") {
            libroColeccionable.calcularBiblioKarmas(1, usuario3) shouldBe 50 + 2000 + 5
        }
    }
})