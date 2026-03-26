package ar.edu.unsam.phm.service

import ar.edu.unsam.phm.domain.EstadoLibro
import ar.edu.unsam.phm.domain.Genero
import ar.edu.unsam.phm.domain.Idioma
import ar.edu.unsam.phm.domain.LibroComun
import ar.edu.unsam.phm.domain.LibroRepository
import ar.edu.unsam.phm.domain.ReservaRepository
import ar.edu.unsam.phm.domain.TipoUsuario
import ar.edu.unsam.phm.domain.Usuario
import ar.edu.unsam.phm.domain.UsuarioRepository
import io.kotest.core.spec.style.DescribeSpec
import java.time.LocalDate

class UsuarioServiceSpec : DescribeSpec({
    var usuarioRepository : UsuarioRepository = UsuarioRepository()
    var reservaRepository : ReservaRepository = ReservaRepository()
    var libroRepository : LibroRepository = LibroRepository()
    var usuarioService : UsuarioService = UsuarioService(usuarioRepository, reservaRepository, libroRepository)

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

    usuarioRepository.create(usuario1)

    var libro1 = LibroComun(
        "",
        "La metamorfosis",
        "",
        Genero.DRAMA,
        "Guido Kafka",
        12,
        "694206661337",
        Idioma.PORTUGUES,
        "reddit",
        LocalDate.now().minusYears(999),
        EstadoLibro.EXCELENTE,
        usuario1
        )

    val libro2 = LibroComun(
        "",
        "1984 black mirror",
        "distopia cyberpunk irl elonmusk neuralink",
        Genero.CIENCIA_FICCION,
        "Juan Carlos Depresion",
        50,
        "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
        Idioma.PORTUGUES,
        "IVREAPANINIOVNI",
        LocalDate.now().minusWeeks(1),
        EstadoLibro.EXCELENTE,
        duenio = usuario1
    )

    usuarioRepository.create(Usuario("name","description","email","12345","city", TipoUsuario.LECTOR_PUBLICADOR, 0, "", LocalDate.now()))

    describe("Funca el Usuario Service???") {

    }
})