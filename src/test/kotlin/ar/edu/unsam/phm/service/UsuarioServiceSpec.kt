package ar.edu.unsam.phm.service

import ar.edu.unsam.phm.domain.*
import ar.edu.unsam.phm.dto.UsuarioActualizacionDTO
import ar.edu.unsam.phm.exception.BusinessException
import ar.edu.unsam.phm.exception.UserNotFoundException
import ar.edu.unsam.phm.repository.LibroRepository
import ar.edu.unsam.phm.repository.ReservaRepository
import ar.edu.unsam.phm.repository.UsuarioRepository
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.shouldBe
import io.mockk.*
import java.lang.reflect.Field
import java.util.*

class UsuarioServiceSpec : DescribeSpec({

    val usuarioRepository = mockk<UsuarioRepository>()
    val reservaRepository = mockk<ReservaRepository>()
    val libroRepository = mockk<LibroRepository>()

    val usuarioService = UsuarioService()

    fun inject(name: String, value: Any) {
        val field: Field = usuarioService.javaClass.getDeclaredField(name)
        field.isAccessible = true
        field.set(usuarioService, value)
    }

    beforeTest {
        clearMocks(usuarioRepository, reservaRepository, libroRepository)

        inject("usuarioRepository", usuarioRepository)
        inject("reservaRepository", reservaRepository)
        inject("libroRepository", libroRepository)
    }

    describe("Actualizar usuario") {

        it("actualiza correctamente cuando datos válidos") {
            val usuario = Usuario(
                "Juan", "desc", "juan@mail.com", "123",
                "BA", TipoUsuario.LECTOR_PUBLICADOR, 0, null, _password = "1234"
            ).apply { id = 1 }

            val dto = UsuarioActualizacionDTO(
                "Juan", "nueva", "nuevo@mail.com", "999",
                "Hurlingham", TipoUsuario.LECTOR_PUBLICADOR, null
            )

            every { usuarioRepository.findById(1) } returns Optional.of(usuario)
            every { usuarioRepository.existsByEmail("nuevo@mail.com") } returns false
            every { usuarioRepository.save(any()) } answers { firstArg() }

            val result = usuarioService.actualizarUsuario(1, dto)

            result.descripcion shouldBe "nueva"
            result.email shouldBe "nuevo@mail.com"

            verify { usuarioRepository.save(usuario) }
        }

        it("falla si pierde rol lector con reservas activas") {
            val usuario = Usuario(
                "Juan", "", "mail", "", "",
                TipoUsuario.LECTOR_PUBLICADOR, 0, null, _password = "1234"
            ).apply { id = 1 }

            val dto = UsuarioActualizacionDTO(
                "Juan", "", "mail", "", "",
                TipoUsuario.PUBLICADOR, null
            )

            every { usuarioRepository.findById(1) } returns Optional.of(usuario)
            every {
                libroRepository.existsByDuenioAndActivoTrue(any())
            } returns false
            every {
                reservaRepository.existsByLectorIdAndFechaHastaGreaterThanEqual(any(), any())
            } returns true

            shouldThrow<BusinessException> {
                usuarioService.actualizarUsuario(1, dto)
            }
        }

        it("falla si pierde rol publicador con libros") {
            val usuario = Usuario(
                "Ana", "", "mail", "", "",
                TipoUsuario.LECTOR_PUBLICADOR, 0, null, _password = "1234"
            ).apply { id = 2 }

            val dto = UsuarioActualizacionDTO(
                "Ana", "", "mail", "", "",
                TipoUsuario.LECTOR, null
            )

            every { usuarioRepository.findById(2) } returns Optional.of(usuario)
            every {
                reservaRepository.existsByLectorIdAndFechaHastaGreaterThanEqual(any(), any())
            } returns false

            every {
                libroRepository.existsByDuenioAndActivoTrue(usuario)
            } returns true

            shouldThrow<BusinessException> {
                usuarioService.actualizarUsuario(2, dto)
            }
        }

        it("falla si el email ya existe") {
            val usuario = Usuario(
                "Pedro", "", "old@mail.com", "1123456789", "Buenos Aires",
                TipoUsuario.LECTOR, 0, null, _password = "1234"
            ).apply { id = 3 }

            val dto = UsuarioActualizacionDTO(
                "Pedro", "", "nuevo@mail.com", "1123456789", "Buenos Aires",
                TipoUsuario.LECTOR, null
            )

            every { usuarioRepository.findById(3) } returns Optional.of(usuario)
            every { usuarioRepository.existsByEmail("nuevo@mail.com") } returns true

            shouldThrow<BusinessException> {
                usuarioService.actualizarUsuario(3, dto)
            }
        }

        it("no valida email si no cambia") {
            val usuario = Usuario(
                "Laura", "", "same@mail.com", "1123456789", "Buenos Aires",
                TipoUsuario.LECTOR, 0, null, _password = "1234"
            ).apply { id = 4 }

            val dto = UsuarioActualizacionDTO(
                "Laura", "nueva", "same@mail.com", "1123456789", "Buenos Aires",
                TipoUsuario.LECTOR, null
            )

            every { usuarioRepository.findById(4) } returns Optional.of(usuario)
            every { usuarioRepository.save(any()) } answers { firstArg() }

            usuarioService.actualizarUsuario(4, dto)

            verify(exactly = 0) { usuarioRepository.existsByEmail(any()) }
        }

        it("lanza error si usuario no existe") {
            every { usuarioRepository.findById(99) } returns Optional.empty()

            val dto = UsuarioActualizacionDTO(
                "X", "", "x@mail.com", "1123456789", "Buenos Aires",
                TipoUsuario.LECTOR, null
            )

            shouldThrow<UserNotFoundException> {
                usuarioService.actualizarUsuario(99, dto)
            }
        }
    }
})