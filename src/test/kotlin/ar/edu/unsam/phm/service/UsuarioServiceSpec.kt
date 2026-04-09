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
import ar.edu.unsam.phm.dto.UsuarioActualizacionDTO
import ar.edu.unsam.phm.exception.BusinessException
import ar.edu.unsam.phm.exception.ElementDoesNotExistException
import ar.edu.unsam.phm.exception.UserNotFoundException
import io.kotest.assertions.any
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import java.time.LocalDate

class UsuarioServiceSpec : DescribeSpec({
    lateinit var usuarioRepository: UsuarioRepository
    lateinit var reservaRepository: ReservaRepository
    lateinit var libroRepository: LibroRepository
    lateinit var usuarioService: UsuarioService

    beforeTest {
        usuarioRepository = mockk(relaxed = true)
        reservaRepository = mockk(relaxed = true)
        libroRepository = mockk(relaxed = true)

        usuarioService = UsuarioService(
            usuarioRepository,
            reservaRepository,
            libroRepository
        )
    }

    describe("UsuarioService") {

        describe("Actualizar usuario"){
            it("actualiza correctamente los campos editables cuando los datos son validos") {
                val usuarioExistente = Usuario(
                    "Juan",
                    "descripcion vieja",
                    "juan@mail.com",
                    "12345",
                    "Buenos Aires",
                    TipoUsuario.LECTOR_PUBLICADOR,
                    0,
                    null
                )
                usuarioExistente.id = 1

                val dto = UsuarioActualizacionDTO(
                    nombre = "Juan",
                    descripcion = "descripcion nueva",
                    email = "nuevo@mail.com",
                    celular = "99999",
                    ciudad = "Hurlingham",
                    tipoUsuario = TipoUsuario.LECTOR_PUBLICADOR,
                    fotoPerfil = null
                )

                every { usuarioRepository.getById(1) } returns usuarioExistente
                every { usuarioRepository.existsByEmail("nuevo@mail.com") } returns false

                val resultado = usuarioService.actualizarUsuario(1, dto)

                resultado.descripcion shouldBe "descripcion nueva"
                resultado.email shouldBe "nuevo@mail.com"
                resultado.celular shouldBe "99999"
                resultado.ciudad shouldBe "Hurlingham"
                resultado.tipoUsuario shouldBe TipoUsuario.LECTOR_PUBLICADOR

                verify(exactly = 1) { usuarioRepository.update(any()) }
            }

            it("lanza excepcion si pierde rol lector y tiene reservas activas o futuras") {
                val usuarioExistente = Usuario(
                    "Juan",
                    "descripcion",
                    "juan@mail.com",
                    "12345",
                    "Buenos Aires",
                    TipoUsuario.LECTOR_PUBLICADOR,
                    0,
                    null
                )
                usuarioExistente.id = 1

                val dto = UsuarioActualizacionDTO(
                    nombre = "Juan",
                    descripcion = "descripcion",
                    email = "juan@mail.com",
                    celular = "12345",
                    ciudad = "Buenos Aires",
                    tipoUsuario = TipoUsuario.PUBLICADOR,
                    fotoPerfil = null
                )

                every { usuarioRepository.getById(1) } returns usuarioExistente
                every { reservaRepository.tieneReservasActivasOFuturas(1) } returns true

                val exception = shouldThrow<BusinessException> {
                    usuarioService.actualizarUsuario(1, dto)
                }

                exception.message shouldBe
                        "No se puede cambiar el tipo de usuario: tiene reservas activas o futuras como lector"

                verify(exactly = 0) { usuarioRepository.update(any()) }
            }

            it("lanza excepcion si pierde rol publicador y tiene libros cargados a su nombre") {
                val usuarioExistente = Usuario(
                    "Ana",
                    "descripcion",
                    "ana@mail.com",
                    "12345",
                    "Buenos Aires",
                    TipoUsuario.LECTOR_PUBLICADOR,
                    0,
                    null
                )
                usuarioExistente.id = 2

                val dto = UsuarioActualizacionDTO(
                    nombre = "Ana",
                    descripcion = "descripcion",
                    email = "ana@mail.com",
                    celular = "12345",
                    ciudad = "Buenos Aires",
                    tipoUsuario = TipoUsuario.LECTOR,
                    fotoPerfil = null
                )

                every { usuarioRepository.getById(2) } returns usuarioExistente
                every { reservaRepository.tieneReservasActivasOFuturas(2) } returns false
                every { libroRepository.tieneLibrosDeDuenio(2) } returns true

                val exception = shouldThrow<BusinessException> {
                    usuarioService.actualizarUsuario(2, dto)
                }

                exception.message shouldBe
                        "No se puede cambiar el tipo de usuario: tiene libros cargados a su nombre"

                verify(exactly = 0) { usuarioRepository.update(any()) }
            }

            it("lanza excepcion si el nuevo email ya existe") {
                val usuarioExistente = Usuario(
                    "Pedro",
                    "descripcion",
                    "pedro@mail.com",
                    "12345",
                    "Buenos Aires",
                    TipoUsuario.LECTOR,
                    0,
                    null
                )
                usuarioExistente.id = 3

                val dto = UsuarioActualizacionDTO(
                    nombre = "Pedro",
                    descripcion = "descripcion",
                    email = "otro@mail.com",
                    celular = "12345",
                    ciudad = "Buenos Aires",
                    tipoUsuario = TipoUsuario.LECTOR,
                    fotoPerfil = null
                )

                every { usuarioRepository.getById(3) } returns usuarioExistente
                every { usuarioRepository.existsByEmail("otro@mail.com") } returns true

                val exception = shouldThrow<BusinessException> {
                    usuarioService.actualizarUsuario(3, dto)
                }

                exception.message shouldBe "Ya existe un usuario con ese email"

                verify(exactly = 0) { usuarioRepository.update(any()) }
            }

            it("no consulta email duplicado si el email no cambio") {
                val usuarioExistente = Usuario(
                    "Laura",
                    "descripcion",
                    "laura@mail.com",
                    "12345",
                    "Buenos Aires",
                    TipoUsuario.LECTOR,
                    0,
                    null
                )
                usuarioExistente.id = 4

                val dto = UsuarioActualizacionDTO(
                    nombre = "Laura",
                    descripcion = "descripcion actualizada",
                    email = "laura@mail.com",
                    celular = "77777",
                    ciudad = "Moron",
                    tipoUsuario = TipoUsuario.LECTOR,
                    fotoPerfil = null
                )

                every { usuarioRepository.getById(4) } returns usuarioExistente

                usuarioService.actualizarUsuario(4, dto)

                verify(exactly = 0) { usuarioRepository.existsByEmail(any()) }
                verify(exactly = 1) { usuarioRepository.update(any()) }
            }

            it("no consulta reservas ni libros si el tipo de usuario no cambio") {
                val usuarioExistente = Usuario(
                    "Mario",
                    "descripcion",
                    "mario@mail.com",
                    "12345",
                    "Buenos Aires",
                    TipoUsuario.PUBLICADOR,
                    0,
                    null
                )
                usuarioExistente.id = 5

                val dto = UsuarioActualizacionDTO(
                    nombre = "Mario",
                    descripcion = "nueva descripcion",
                    email = "mario_nuevo@mail.com",
                    celular = "11111",
                    ciudad = "Ituzaingo",
                    tipoUsuario = TipoUsuario.PUBLICADOR,
                    fotoPerfil = null
                )

                every { usuarioRepository.getById(5) } returns usuarioExistente
                every { usuarioRepository.existsByEmail("mario_nuevo@mail.com") } returns false

                usuarioService.actualizarUsuario(5, dto)

                verify(exactly = 0) { reservaRepository.tieneReservasActivasOFuturas(any()) }
                verify(exactly = 0) { libroRepository.tieneLibrosDeDuenio(any()) }
                verify(exactly = 1) { usuarioRepository.update(any()) }
            }

            it("lanza excepcion si el usuario no existe") {
                every { usuarioRepository.getById(99) } returns null

                val dto = UsuarioActualizacionDTO(
                    nombre = "X",
                    descripcion = "X",
                    email = "x@mail.com",
                    celular = "123",
                    ciudad = "X",
                    tipoUsuario = TipoUsuario.LECTOR,
                    fotoPerfil = null
                )

                val exception = shouldThrow<UserNotFoundException> {
                    usuarioService.actualizarUsuario(99, dto)
                }

                exception.message shouldBe "Usuario 99 no encontrado"
            }

        }
    }
})