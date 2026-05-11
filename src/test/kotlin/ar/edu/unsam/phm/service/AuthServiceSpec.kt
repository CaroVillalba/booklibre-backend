package ar.edu.unsam.phm.service

import ar.edu.unsam.phm.domain.TipoUsuario
import ar.edu.unsam.phm.domain.Usuario
import ar.edu.unsam.phm.dto.LoginUserDTO
import ar.edu.unsam.phm.dto.RegisterUserDTO
import ar.edu.unsam.phm.dto.TokenResponseDTO
import ar.edu.unsam.phm.exception.InvalidCredentialsException
import ar.edu.unsam.phm.exception.UserConflictError
import ar.edu.unsam.phm.exception.UserNotFoundException
import ar.edu.unsam.phm.repository.RefreshTokenRepository
import ar.edu.unsam.phm.repository.UsuarioRepository
import ar.edu.unsam.phm.security.TokenUtils
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.mockk.*
import java.lang.reflect.Field

class AuthServiceSpec : DescribeSpec({

    val usuarioRepo = mockk<UsuarioRepository>()
    val tokenUtils = mockk<TokenUtils>()
    val refreshTokenRepo = mockk<RefreshTokenRepository>()

    val authService = AuthService()

    // 🔧 helper para inyectar privados
    fun inject(fieldName: String, value: Any) {
        val field: Field = authService.javaClass.getDeclaredField(fieldName)
        field.isAccessible = true
        field.set(authService, value)
    }

    beforeTest {
        clearMocks(usuarioRepo, tokenUtils, refreshTokenRepo)

        inject("usuarioRepository", usuarioRepo)
        inject("tokenUtils", tokenUtils)
        inject("refreshTokenRepository", refreshTokenRepo)
    }

    describe("Registro de Usuarios") {

        it("Debe registrar un usuario exitosamente si no hay conflictos") {
            val dto = RegisterUserDTO("nuevoUser", "test@test.com", "pass123", TipoUsuario.LECTOR)

            every { usuarioRepo.searchByExactUsername("nuevoUser") } returns null
            every { usuarioRepo.searchByExactEmail("test@test.com") } returns null
            every { usuarioRepo.save(any()) } answers { firstArg() }

            authService.register(dto)

            verify {
                usuarioRepo.save(match {
                    it.nombre == "nuevoUser" && it.email == "test@test.com"
                })
            }
        }

        it("Debe fallar si el nombre de usuario ya existe") {
            val dto = RegisterUserDTO("existente", "mail@test.com","p", TipoUsuario.LECTOR)

            every { usuarioRepo.searchByExactUsername("existente") } returns mockk()
            every { usuarioRepo.searchByExactEmail("mail@test.com") } returns null

            val ex = shouldThrow<UserConflictError> {
                authService.register(dto)
            }

            ex.message shouldContain "conflictos"
        }

        it("Debe fallar si el email ya existe") {
            val dto = RegisterUserDTO("user", "existe@test.com", "p", TipoUsuario.LECTOR)

            every { usuarioRepo.searchByExactUsername("user") } returns null
            every { usuarioRepo.searchByExactEmail("existe@test.com") } returns mockk()

            val ex = shouldThrow<UserConflictError> {
                authService.register(dto)
            }

            ex.message shouldContain "conflictos"
        }
    }

    describe("Login de Usuarios") {

        it("Debe retornar TokenResponseDTO si las credenciales son válidas") {
            val usuario = Usuario(
                "Juan", "", "juan@test.com", "", "",
                TipoUsuario.LECTOR, 0, null, _password = "password123"
            )
            usuario.id = 50

            every { usuarioRepo.searchByExactEmail("juan@test.com") } returns usuario
            every { tokenUtils.createToken(any(), any(), any()) } returns "access-token"
            every { tokenUtils.generateRefreshToken() } returns "refresh-token"
            every { tokenUtils.getRefreshTokenExpirationDays() } returns 7
            every { tokenUtils.hashToken(any()) } returns "hash"
            every { refreshTokenRepo.save(any()) } answers { firstArg() }

            val result = authService.login(
                LoginUserDTO("juan@test.com", "password123", true)
            )

            result shouldBe TokenResponseDTO("access-token", "refresh-token")
        }

        it("Debe fallar si el email no existe") {
            every { usuarioRepo.searchByExactEmail("noexiste@test.com") } returns null

            shouldThrow<UserNotFoundException> {
                authService.login(LoginUserDTO("noexiste@test.com", "123", true))
            }
        }

        it("Debe fallar si la contraseña es incorrecta") {
            val usuario = Usuario(
                "Juan", "", "juan@test.com", "", "",
                TipoUsuario.LECTOR, 0, null, _password = "correcta"
            )

            every { usuarioRepo.searchByExactEmail("juan@test.com") } returns usuario

            shouldThrow<InvalidCredentialsException> {
                authService.login(LoginUserDTO("juan@test.com", "incorrecta", true))
            }
        }
    }
})