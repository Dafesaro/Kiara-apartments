package it.fioredamalfi.backend.reserva;

import java.time.LocalDate;
import java.util.List;

/**
 * "Acaba de crearse una reserva". Lo publica ReservaService y lo escucha quien le interese
 * (hoy, los avisos por email; mañana, quizá otra cosa) sin que ReservaService los conozca.
 *
 * Lleva copias de los datos (no la entidad Reserva) porque se usa después de cerrar la transacción.
 *
 * @param idioma "it" o "en": idioma en el que el cliente usaba la web
 */
public record ReservaCreadaEvent(
        List<Long> ids,
        List<String> apartamentos,
        LocalDate checkIn,
        LocalDate checkOut,
        long noches,
        int huespedes,
        String nombre,
        String apellido,
        String email,
        String telefono,
        String pais,
        String mensaje,
        String idioma) {
}
