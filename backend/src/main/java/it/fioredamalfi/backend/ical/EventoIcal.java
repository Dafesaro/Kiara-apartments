package it.fioredamalfi.backend.ical;

import java.time.LocalDate;

/**
 * Un evento de un calendario iCal (un bloque "BEGIN:VEVENT ... END:VEVENT").
 *
 * inicio = primer día ocupado; fin = día de salida (no incluido), igual que en Reserva.
 */
public record EventoIcal(String uid, LocalDate inicio, LocalDate fin, String resumen) {
}
