package it.fioredamalfi.backend.error;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Convierte las excepciones en respuestas JSON claras para el front.
 *
 * @RestControllerAdvice: se aplica a todos los controladores. Cuando un método lanza
 * una excepción, Spring busca aquí un @ExceptionHandler para ese tipo.
 *
 * ProblemDetail es el formato estándar de errores HTTP (RFC 9457):
 *   { "status": 409, "title": "Conflict", "detail": "Rosa no está disponible en esas fechas." }
 */
@RestControllerAdvice
public class ManejadorErrores {

    /** Nuestros errores de negocio (fechas ocupadas, apartamento inexistente...). */
    @ExceptionHandler(ApiException.class)
    public ProblemDetail errorDeNegocio(ApiException e) {
        return ProblemDetail.forStatusAndDetail(e.getEstado(), e.getMessage());
    }

    /** Fallos de @Valid: devuelve qué campo falló y por qué. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail datosInvalidos(MethodArgumentNotValidException e) {
        Map<String, String> campos = new LinkedHashMap<>();
        for (FieldError error : e.getBindingResult().getFieldErrors()) {
            campos.putIfAbsent(error.getField(), error.getDefaultMessage());
        }
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST, "Hay campos con errores.");
        problema.setProperty("campos", campos);
        return problema;
    }

    /** JSON roto o con formato incorrecto (p. ej. una fecha que no es fecha). */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail jsonIlegible(HttpMessageNotReadableException e) {
        return ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST, "El cuerpo de la petición no es válido o tiene un formato incorrecto.");
    }
}
