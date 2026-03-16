package ar.edu.unsam.phm.service

import ar.edu.unsam.phm.domain.UsuarioRepository
import ar.edu.unsam.phm.dto.RegisterUserDTO
import ar.edu.unsam.phm.exception.UserConflictError
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.DescribeSpec

class AuthServiceSpec : DescribeSpec({
    lateinit var authService: AuthService
    lateinit var userRepository: UsuarioRepository

    describe("Registro de usuarios") {
        userRepository = UsuarioRepository()
        authService = AuthService(userRepository)

        authService.register(RegisterUserDTO("user1","user1@test.com","1234556"))

        it("no se puede crear un usuario con el mismo username") {
            shouldThrow <UserConflictError>{
                authService.register(RegisterUserDTO("user1","user1diferente@test.com","1234556"))
            }
        }

        it("no se puede crear un usuario con el mismo email") {
            shouldThrow <UserConflictError>{
                authService.register(RegisterUserDTO("user2","user1@test.com","1234556"))
            }
        }
    }
})