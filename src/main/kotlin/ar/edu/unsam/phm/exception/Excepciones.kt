package ar.edu.unsam.phm.exception

class TipoLibroDesconocidoException(override val message: String) : RuntimeException()

class BusinessException(override var message: String) : RuntimeException()

class ElementDoesNotExistException(override var message: String) : RuntimeException()

class UserConflictError(override var message: String, var errors: String) : RuntimeException()

class UserNotFoundException(override var message: String) : RuntimeException()

class PasswordDoesntMatchException(override var message: String) : RuntimeException()