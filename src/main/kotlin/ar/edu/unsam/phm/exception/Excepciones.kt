package ar.edu.unsam.phm.exception

import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.ResponseStatus

// 400 - Bad Request
@ResponseStatus(HttpStatus.BAD_REQUEST)
class BusinessException(message: String) : RuntimeException(message)

@ResponseStatus(HttpStatus.BAD_REQUEST)
class TipoLibroDesconocidoException(message: String) : RuntimeException(message)

@ResponseStatus(HttpStatus.BAD_REQUEST)
class MissingCredentialsException(message: String) : RuntimeException(message)

// 404 - Not Found
@ResponseStatus(HttpStatus.NOT_FOUND)
class ElementDoesNotExistException(message: String) : RuntimeException(message)

@ResponseStatus(HttpStatus.NOT_FOUND)
class UserNotFoundException(message: String) : RuntimeException(message)

// 401 - Unauthorized
@ResponseStatus(HttpStatus.UNAUTHORIZED)
class PasswordDoesntMatchException(message: String) : RuntimeException(message)

@ResponseStatus(HttpStatus.UNAUTHORIZED)
class TokenExpiredException(message: String) : RuntimeException(message)

// 409 - Conflict
@ResponseStatus(HttpStatus.CONFLICT)
class UserConflictError(message: String) : Exception(message)