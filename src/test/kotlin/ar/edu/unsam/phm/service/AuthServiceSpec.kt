package ar.edu.unsam.phm.service

import ar.edu.unsam.phm.domain.TipoUsuario
import ar.edu.unsam.phm.domain.Usuario
import ar.edu.unsam.phm.domain.UsuarioRepository
import ar.edu.unsam.phm.dto.LoginUserDTO
import ar.edu.unsam.phm.dto.RegisterUserDTO
import ar.edu.unsam.phm.exception.PasswordDoesntMatchException
import ar.edu.unsam.phm.exception.UserConflictError
import ar.edu.unsam.phm.exception.UserNotFoundException
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.mockk.clearMocks
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify

class AuthServiceSpec : DescribeSpec({

    val usuarioRepo = mockk<UsuarioRepository>()
    val authService = AuthService(usuarioRepo, tokenUtils)

    beforeTest {
        clearMocks(usuarioRepo)
    }

    describe("Registro de Usuarios") {

        it("Debe registrar un usuario exitosamente si no hay conflictos") {
            val dto = RegisterUserDTO("nuevoUser", "test@test.com", "pass123")

            // Mockeamos que no exista nadie con ese nombre ni email
            every { usuarioRepo.searchByExactUsername("nuevoUser") } returns null
            every { usuarioRepo.searchByExactEmail("test@test.com") } returns null

            every { usuarioRepo.create(any()) } returns Unit

            authService.register(dto)

            // Verificamos que se llamó al create con un objeto Usuario que tenga los datos del DTO
            verify(exactly = 1) {
                usuarioRepo.create(match {
                    it.nombre == "nuevoUser" && it.email == "test@test.com"
                })
            }
        }

        it("Debe fallar si el nombre de usuario ya existe") {
            val dto = RegisterUserDTO("existente", "mail@test.com","p")

            every { usuarioRepo.searchByExactUsername("existente") } returns mockk()
            every { usuarioRepo.searchByExactEmail("mail@test.com") } returns null

            val ex = shouldThrow<UserConflictError> {
                authService.register(dto)
            }

            ex.errors shouldContain "USERNAME_ALREADY_EXISTS"
        }

        it("Debe fallar si el email ya existe") {
            val dto = RegisterUserDTO("user", "existe@test.com", "p")
            val usuarioExistente = mockk<Usuario>()

            every { usuarioRepo.searchByExactUsername("user") } returns null
            every { usuarioRepo.searchByExactEmail("existe@test.com") } returns usuarioExistente

            val ex = shouldThrow<UserConflictError> {
                authService.register(dto)
            }
            ex.errors shouldContain "EMAIL_ALREADY_EXISTS"
        }

        it("Debe reportar ambos conflictos si nombre y email ya existen") {
            val dto = RegisterUserDTO("admin", "admin@test.com", "p")

            every { usuarioRepo.searchByExactUsername("admin") } returns mockk()
            every { usuarioRepo.searchByExactEmail("admin@test.com") } returns mockk()

            val ex = shouldThrow<UserConflictError> {
                authService.register(dto)
            }
            ex.errors shouldContain "USERNAME_ALREADY_EXISTS"
            ex.errors shouldContain "EMAIL_ALREADY_EXISTS"
        }
    }

    describe("Login de Usuarios") {

        it("Debe retornar el ID del usuario como String si las credenciales son válidas") {
            val usuarioReal = Usuario("Juan", "", "juan@test.com", "", "", TipoUsuario.LECTOR, 0, null, password = "password123")
            usuarioReal.id = 50

            every { usuarioRepo.searchByExactEmail("juan@test.com") } returns usuarioReal

            val loginDto = LoginUserDTO("juan@test.com", "password123", true)
            val result = authService.login(loginDto)

            result shouldBe "50"
        }

        it("Debe fallar si el email no existe") {
            every { usuarioRepo.searchByExactEmail("noexiste@test.com") } returns null

            val loginDto = LoginUserDTO("noexiste@test.com", "123",true)

            shouldThrow<UserNotFoundException> {
                authService.login(loginDto)
            }.message shouldBe "No se encontro un usuario con ese email"
        }

        it("Debe fallar si la contraseña es incorrecta") {
            val usuarioReal = Usuario("Juan", "", "juan@test.com", "", "", TipoUsuario.LECTOR, 0, null, password = "correcta")
            every { usuarioRepo.searchByExactEmail("juan@test.com") } returns usuarioReal

            val loginDto = LoginUserDTO("juan@test.com", "incorrecta", true)

            shouldThrow<PasswordDoesntMatchException> {
                authService.login(loginDto)
            }.message shouldBe "La password no coincide"
        }
    }
})