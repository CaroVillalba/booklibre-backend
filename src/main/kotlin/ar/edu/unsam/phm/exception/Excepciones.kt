package ar.edu.unsam.phm.exception

import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.ResponseStatus

@ResponseStatus(HttpStatus.BAD_REQUEST)
class TipoLibroDesconocidoException(override val message: String) : RuntimeException()

@ResponseStatus(HttpStatus.BAD_REQUEST)
class BusinessException(override var message: String) : RuntimeException()

@ResponseStatus(HttpStatus.NOT_FOUND)
class ElementDoesNotExistException(override var message: String) : RuntimeException()

@ResponseStatus(HttpStatus.UNAUTHORIZED)
class UserConflictError(override var message: String, var errors: String) : RuntimeException()

@ResponseStatus(HttpStatus.NOT_FOUND)
class UserNotFoundException(override var message: String) : RuntimeException()

@ResponseStatus(HttpStatus.BAD_REQUEST)
class MissingCredentialsException(override var message: String) : RuntimeException()

@ResponseStatus(HttpStatus.UNAUTHORIZED)
class PasswordDoesntMatchException(override var message: String) : RuntimeException()