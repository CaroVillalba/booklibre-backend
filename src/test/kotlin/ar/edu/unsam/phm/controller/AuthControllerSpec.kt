package ar.edu.unsam.phm.controller

import ar.edu.unsam.phm.dto.LoginUserDTO
import ar.edu.unsam.phm.dto.TokenResponseDTO
import ar.edu.unsam.phm.exception.InvalidCredentialsException
import ar.edu.unsam.phm.exception.UserNotFoundException
import ar.edu.unsam.phm.service.AuthService
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.mockk
import org.springframework.http.HttpStatus

class AuthControllerSpec : DescribeSpec({

    val authService = mockk<AuthService>()
    val controller = AuthController(authService)

    describe("AuthController") {

        describe("Login") {
            it("Debe devolver 200 y el userId si las credenciales son válidas") {
                every { authService.login(any()) } returns TokenResponseDTO("user-123", "token-123")

                val response = controller.login(
                    LoginUserDTO(
                        "test@test.com",
                        "1234",
                        false)
                )

                response shouldBe TokenResponseDTO("user-123", "token-123")
            }

            it("Debe lanzar un UserNotFoundException si el usuario no existe") {
                every { authService.login(any()) } throws UserNotFoundException("No existe")

                shouldThrow <UserNotFoundException> {
                    controller.login(
                        LoginUserDTO(
                            "error@test.com",
                            "1234",
                            false
                        )
                    )
                }
            }

            it("Debe devolver 401 si la contraseña es incorrecta") {
                every { authService.login(any()) } throws InvalidCredentialsException("Error")

                shouldThrow <InvalidCredentialsException> {
                    controller.login(
                        LoginUserDTO(
                            "test@test.com",
                            "wrong",
                            false
                        )
                    )
                }
            }
        }
    }
})