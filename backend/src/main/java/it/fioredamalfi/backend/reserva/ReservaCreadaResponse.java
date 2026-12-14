package it.fioredamalfi.backend.reserva;

import java.time.LocalDate;
import java.util.List;

/**
 * Respuesta al crear una reserva. Devuelve una lista de ids porque
 * "entrambi" crea una reserva por cada apartamento.
 */
public record ReservaCreadaResponse(
        List<Long> ids,
        List<String> apartamentos,
        LocalDate checkIn,
        LocalDate checkOut,
        long noches,
        EstadoReserva estado) {
}
