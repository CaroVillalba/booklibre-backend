package ar.edu.unsam.phm.exception

class TipoLibroDesconocidoException(override val message: String) : Exception()

class BusinessException(override var message: String) : Exception()

class ElementDoesNotExistException(override var message: String) : Exception()

class UserConflictError(override var message: String, var errors: String) : Exception()

class UserNotFoundException(override var message: String) : Exception()

class PasswordDoesntMatchException(override var message: String) : Exception()