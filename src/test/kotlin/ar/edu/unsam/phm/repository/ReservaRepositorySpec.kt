package ar.edu.unsam.phm.repository

import ar.edu.unsam.phm.domain.EstadoLibro
import ar.edu.unsam.phm.domain.Genero
import ar.edu.unsam.phm.domain.Idioma
import ar.edu.unsam.phm.domain.LibroComun
import ar.edu.unsam.phm.domain.LibroConDedicatoria
import ar.edu.unsam.phm.domain.Resenia
import ar.edu.unsam.phm.domain.Reserva
import ar.edu.unsam.phm.domain.TipoUsuario
import ar.edu.unsam.phm.domain.Usuario
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest
import org.springframework.data.domain.PageRequest
import org.springframework.test.context.TestPropertySource
import java.time.LocalDate
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@DataJpaTest
@TestPropertySource(properties = [
    "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
    "spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;MODE=PostgreSQL" // Si usas Postgres en prod
])
class ReservaRepositorySpec {
    @Autowired lateinit var libroRepository: LibroRepository
    @Autowired lateinit var usuarioRepository: UsuarioRepository
    @Autowired lateinit var reservaRepository: ReservaRepository

    @Test
    fun `Test de ReservaRepository`() {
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
        var libroTest = LibroComun("", "El Libro Troll", "El libro del rubius",
            Genero.DRAMA, "elrubius", 198, "9788499983196", Idioma.ESPANOL,
            "Ediciones Martínez Roca", LocalDate.of(2014, 5, 27),
            EstadoLibro.EXCELENTE, usuarioTest
        )
        val libroTest2 = LibroConDedicatoria(
            "","Luna de Pluton", "Mi Libro", Genero.CIENCIA_FICCION,"Dross",
            472, "9788467046489", Idioma.ESPANOL, "Espasa Infantil",
            LocalDate.of(2015, 11, 12),
            EstadoLibro.EXCELENTE, usuarioTest
        )

        val libroTest3 = LibroConDedicatoria(
            "", "El Manifiesto Comunista", "bruh", Genero.LITERATURA,
            "Karl Marx", 96, "9788499427652", Idioma.INGLES,"Austral",
            LocalDate.of(1848,2,21),EstadoLibro.EXCELENTE,usuarioTest2
            )

        val reserva1 = Reserva(usuarioTest2, libroTest,
            LocalDate.now().minusDays(2),
            LocalDate.now().plusYears(9999)
            )

        val reserva2 = Reserva(usuarioTest2, libroTest2,
            LocalDate.now().minusDays(2),
            LocalDate.now().plusYears(9999)
            )

        val reserva3 = Reserva(usuarioTest, libroTest3,
            LocalDate.now().minusDays(1),
            LocalDate.now().plusYears(9999)
            )

        usuarioRepository.save(usuarioTest)
        usuarioRepository.save(usuarioTest2)

        libroRepository.save(libroTest)
        libroRepository.save(libroTest2)
        libroRepository.save(libroTest3)

        reservaRepository.save(reserva1)
        reservaRepository.save(reserva2)
        reservaRepository.save(reserva3)

        /////////////////////////// findPrestadosAMi ///////////////////////////
        val page = PageRequest.of(0,3)
        //Para usuarioTest
        var prestadosAMi = reservaRepository.findPrestadosAMi(usuarioTest.id!!, "", page).content
        assertFalse(reserva1 in prestadosAMi)
        assertFalse(reserva2 in prestadosAMi)
        assertTrue(reserva3 in prestadosAMi)
        //Para usuarioTest2
        prestadosAMi = reservaRepository.findPrestadosAMi(usuarioTest2.id!!, "", page).content
        assertTrue(reserva1 in prestadosAMi)
        assertTrue(reserva2 in prestadosAMi)
        assertFalse(reserva3 in prestadosAMi)

        /////////////////////////// findPrestadosPorMi ///////////////////////////
        //Para usuarioTest
        var prestadosPorMi = reservaRepository.findPrestadosPorMi(usuarioTest.id!!, "", page).content
        assertTrue(reserva1 in prestadosPorMi)
        assertTrue(reserva2 in prestadosPorMi)
        assertFalse(reserva3 in prestadosPorMi)
        //Para usuarioTest2
        prestadosPorMi = reservaRepository.findPrestadosPorMi(usuarioTest2.id!!, "", page).content
        assertFalse(reserva1 in prestadosPorMi)
        assertFalse(reserva2 in prestadosPorMi)
        assertTrue(reserva3 in prestadosPorMi)
    }
}