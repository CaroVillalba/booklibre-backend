package ar.edu.unsam.phm.exception

class TipoLibroDesconocidoException(override val message: String) : Exception()

class BusinessException(override var message: String) : Exception()

class ElementDoesNotExistException(override var message: String) : Exception()
