package it.fioredamalfi.backend.reserva;

/**
 * Estados por los que pasa una reserva.
 *
 * enum = un tipo con un número fijo de valores posibles. Evita errores como escribir "pendiete".
 */
public enum EstadoReserva {
    /** Llegó por el formulario; el dueño aún no la ha confirmado. Ya bloquea las fechas. */
    PENDIENTE,
    /** El dueño la confirmó (recibió el anticipo). */
    CONFIRMADA,
    /** Cancelada: libera las fechas. */
    CANCELADA
}
