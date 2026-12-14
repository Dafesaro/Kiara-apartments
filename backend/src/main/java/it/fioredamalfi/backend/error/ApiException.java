package it.fioredamalfi.backend.error;

import org.springframework.http.HttpStatus;

/**
 * Error de negocio que se convierte en una respuesta HTTP con un código concreto.
 *
 * Extiende RuntimeException (herencia): se puede lanzar con "throw" sin declararla en cada método.
 * Los métodos estáticos son atajos para los casos más comunes.
 */
public class ApiException extends RuntimeException {

    private final HttpStatus estado;

    public ApiException(HttpStatus estado, String mensaje) {
        super(mensaje);
        this.estado = estado;
    }

    public HttpStatus getEstado() {
        return estado;
    }

    /** 400: los datos no tienen sentido (p. ej. salida antes que llegada). */
    public static ApiException solicitudInvalida(String mensaje) {
        return new ApiException(HttpStatus.BAD_REQUEST, mensaje);
    }

    /** 404: no existe lo que se pidió. */
    public static ApiException noEncontrado(String mensaje) {
        return new ApiException(HttpStatus.NOT_FOUND, mensaje);
    }

    /** 409: conflicto con el estado actual (p. ej. fechas ya ocupadas). */
    public static ApiException conflicto(String mensaje) {
        return new ApiException(HttpStatus.CONFLICT, mensaje);
    }
}
