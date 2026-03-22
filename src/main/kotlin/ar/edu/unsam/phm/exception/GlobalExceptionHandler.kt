package ar.edu.unsam.phm.exception

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import java.time.LocalDateTime

@RestControllerAdvice
class GlobalExceptionHandler {

    data class ErrorResponse(
        val status: Int,
        val error: String,
        val message: String,
        val timestamp: LocalDateTime = LocalDateTime.now()
    )

    @ExceptionHandler(UserNotFoundException::class)
    fun handleUserNotFoundException(ex: UserNotFoundException): ResponseEntity<ErrorResponse> {
        return ResponseEntity(
            ErrorResponse(404, "NOT_FOUND", ex.message),
            HttpStatus.NOT_FOUND
        )
    }

    @ExceptionHandler(UserConflictError::class)
    fun handleConflict(ex: UserConflictError): ResponseEntity<ErrorResponse> {
        return ResponseEntity(
            ErrorResponse(409, "CONFLICT", ex.errors),
            HttpStatus.CONFLICT
        )
    }

    @ExceptionHandler(
        BusinessException::class,
        PasswordDoesntMatchException::class,
        TipoLibroDesconocidoException::class
    )
    fun handleBadRequest(ex: RuntimeException): ResponseEntity<ErrorResponse> {
        return ResponseEntity(
            ErrorResponse(400, "BAD_REQUEST", ex.message ?: "Error"),
            HttpStatus.BAD_REQUEST
        )
    }

    @ExceptionHandler(ElementDoesNotExistException::class)
    fun handleElementNotFound(ex: ElementDoesNotExistException): ResponseEntity<ErrorResponse> {
        return ResponseEntity(
            ErrorResponse(404, "NOT_FOUND", ex.message),
            HttpStatus.NOT_FOUND
        )
    }

    @ExceptionHandler(Exception::class)
    fun handleGeneric(ex: Exception): ResponseEntity<ErrorResponse> {
        return ResponseEntity(
            ErrorResponse(500, "INTERNAL_SERVER_ERROR", "Error interno del servidor"),
            HttpStatus.INTERNAL_SERVER_ERROR
        )
    }
}