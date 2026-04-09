package ar.edu.unsam.phm.exception

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import java.time.LocalDateTime
import com.fasterxml.jackson.databind.exc.InvalidFormatException
import org.springframework.http.converter.HttpMessageNotReadableException

@RestControllerAdvice
class GlobalExceptionHandler {

    data class ErrorResponse(
        val status: Int,
        val error: String,
        val message: String,
        val timestamp: LocalDateTime = LocalDateTime.now()
    )

    @ExceptionHandler(InvalidFormatException::class)
    fun handleInvalidFormat(ex: InvalidFormatException): ResponseEntity<ErrorResponse> {
        val fieldName = ex.path.joinToString(".") { it.fieldName }
        val valueSent = ex.value
        val targetType = ex.targetType.simpleName

        val message = "El valor '$valueSent' no es válido para el campo '$fieldName'. Se esperaba un tipo: $targetType."

        return ResponseEntity(
            ErrorResponse(400, "BAD_REQUEST", message),
            HttpStatus.BAD_REQUEST
        )
    }

    @ExceptionHandler(HttpMessageNotReadableException::class)
    fun handleMessageNotReadable(ex: HttpMessageNotReadableException): ResponseEntity<ErrorResponse> {
        val message = "Error en el formato del JSON o campo obligatorio ausente: ${ex.mostSpecificCause.message}"

        return ResponseEntity(
            ErrorResponse(400, "BAD_REQUEST", message),
            HttpStatus.BAD_REQUEST
        )
    }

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

    @ExceptionHandler(        PasswordDoesntMatchException::class)
    fun handleUnauthorized(ex: PasswordDoesntMatchException): ResponseEntity<ErrorResponse> {
        return ResponseEntity(
            ErrorResponse(401, "UNAUTHORIZED", ex.message),
            HttpStatus.UNAUTHORIZED
        )
    }

    @ExceptionHandler(
        BusinessException::class,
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