package ar.edu.unsam.phm.exception

import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.ResponseStatus

class TipoLibroDesconocidoException(override val message: String) : RuntimeException()

class BusinessException(override var message: String) : RuntimeException()

class ElementDoesNotExistException(override var message: String) : RuntimeException()

class UserConflictError(override var message: String, var errors: String) : RuntimeException()

class UserNotFoundException(override var message: String) : RuntimeException()

class PasswordDoesntMatchException(override var message: String) : RuntimeException()