package ar.edu.unsam.phm.repository

import ar.edu.unsam.phm.domain.EstadoLibro
import ar.edu.unsam.phm.domain.Genero
import ar.edu.unsam.phm.domain.Idioma
import ar.edu.unsam.phm.domain.LibroColeccionable
import ar.edu.unsam.phm.domain.LibroComun
import ar.edu.unsam.phm.domain.LibroConDedicatoria
import ar.edu.unsam.phm.domain.Resenia
import ar.edu.unsam.phm.domain.Reserva
import ar.edu.unsam.phm.domain.TipoUsuario
import ar.edu.unsam.phm.domain.Usuario
import io.kotest.core.spec.style.DescribeSpec
import org.hibernate.query.Page
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest
import org.springframework.data.domain.PageRequest
import org.springframework.test.context.TestPropertySource
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

@DataJpaTest
@TestPropertySource(properties = [
    "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
    "spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;MODE=PostgreSQL" // Si usas Postgres en prod
])
class LibroRepositorySpec {
    @Autowired lateinit var libroRepository: LibroRepository
    @Autowired lateinit var usuarioRepository: UsuarioRepository
    @Autowired lateinit var reservaRepository: ReservaRepository

    @Test
    fun `Test de LibroRepository`() {
        var usuarioTest = Usuario("Usuario De Testeo No Molestar",
            "No cargaste Counter Strike: Source",
            "test@protonmail.com",
            "1234567890",
            "teheran",
            TipoUsuario.LECTOR_PUBLICADOR,
            0,
            "",
            LocalDate.now(),
            "eyvegetatuereselmejoryoutuber")
        var usuarioTest2 = Usuario("","","","","",
            TipoUsuario.LECTOR,0,"",LocalDate.now(),""
        )
        var libroTest = LibroComun(
            "",
            "El Libro Troll",
            "El libro del rubius",
            Genero.DRAMA,
            "elrubius",
            198,
            "9788499983196",
            Idioma.ESPANOL,
            "Ediciones Martínez Roca",
            LocalDate.of(2014, 5, 27),
            EstadoLibro.EXCELENTE,
            usuarioTest
        )
        val libroTest2 = LibroConDedicatoria(
            "","Luna de Pluton", "Mi Libro", Genero.CIENCIA_FICCION,"Dross",
            472, "9788467046489", Idioma.ESPANOL, "Espasa Infantil",
            LocalDate.of(2015, 11, 12),
            EstadoLibro.EXCELENTE, usuarioTest
        )
        //Libro reservado
        val libroTest3 = LibroConDedicatoria(
            "", "El Manifiesto Comunista", "bruh", Genero.LITERATURA,
            "Karl Marx", 96, "9788499427652", Idioma.INGLES,"Austral",
            LocalDate.of(1848,2,21),EstadoLibro.EXCELENTE,usuarioTest
        )

        val reserva1 = Reserva(usuarioTest, libroTest2,
            LocalDate.now().minusDays(2),
            LocalDate.now().minusDays(1),
            Resenia(1.0,"booooo",LocalDate.now(), usuarioTest),
            123)

        val reserva2 = Reserva(usuarioTest, libroTest2,
            LocalDate.now().minusDays(2),
            LocalDate.now().minusDays(1),
            Resenia(5.0,"godiano y anashe",LocalDate.now(), usuarioTest),
            123)

        val reserva3 = Reserva(usuarioTest2, libroTest3,
            LocalDate.now().minusDays(1), LocalDate.now().plusYears(9999),
            )

        libroTest2.agregarReserva(reserva1)
        libroTest2.agregarReserva(reserva2)
        libroTest3.agregarReserva(reserva3)

        usuarioRepository.save(usuarioTest)
        usuarioRepository.save(usuarioTest2)
        libroRepository.save(libroTest)
        libroRepository.save(libroTest2)
        libroRepository.save(libroTest3)


        //////////// Preguntas boludas para testear el test ///////////////////////////////
        //Cantidad correcta?
        assertEquals(3, libroRepository.count(), "cantidad correcta?")

        //AVG correcto?
        assertEquals(3.0, libroRepository.findRatingPromedioByLibroId(libroTest2.id!!), "AVG correcto?")

        //Devuelve los libros????????????
        val findall = libroRepository.findAll().toList()
        assertContains(findall, libroTest)
        assertContains(findall, libroTest2)
        assertContains(findall, libroTest3)

        //////////// Preguntas reales
        //Devuelve los libros que estan disponibles (y no los que no???)????????????
        var page = PageRequest.of(0, 3)
        val disponibles = libroRepository.findDisponiblesByDuenioId(usuarioTest.id!!, LocalDate.now(), page).content

        assertTrue(libroTest in disponibles )
        assertTrue(libroTest2 in disponibles )
        assertFalse(libroTest3 in disponibles)

        //Devuelve los libros que estan prestados????????????????
        page = PageRequest.of(0, 3)

        val prestados = libroRepository.findPrestadosByDuenioId(usuarioTest.id!!, LocalDate.now(), page).content
        assertFalse(libroTest in prestados)
        assertFalse(libroTest2 in prestados)
        assertTrue(libroTest3 in prestados)
    }

    //TODO TESTS QUE FALTAN: findTodosConDisponibilidadByDuenioId, searchPagedAndOrdered
}