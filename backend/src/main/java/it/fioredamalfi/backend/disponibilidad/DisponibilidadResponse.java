package it.fioredamalfi.backend.disponibilidad;

import java.time.LocalDate;
import java.util.List;

/**
 * Noches ocupadas de un apartamento (o de los dos, con "entrambi") en un rango de fechas.
 *
 * Una "noche ocupada" con fecha 10 significa que alguien duerme allí la noche del 10 al 11.
 * El front pinta esas fechas como no disponibles en el calendario.
 */
public record DisponibilidadResponse(
        String apartamento,
        LocalDate desde,
        LocalDate hasta,
        List<LocalDate> nochesOcupadas) {
}
