package it.fioredamalfi.backend.ical;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Escribe un archivo iCal (.ics) a partir de una lista de eventos.
 *
 * El estándar (RFC 5545) pide que las líneas terminen en "\r\n" (CRLF), no solo "\n".
 */
public final class GeneradorIcal {

    private static final String FIN_LINEA = "\r\n";
    private static final DateTimeFormatter FECHA = DateTimeFormatter.BASIC_ISO_DATE;
    private static final DateTimeFormatter MARCA_TIEMPO =
            DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'").withZone(ZoneOffset.UTC);

    private GeneradorIcal() {
    }

    public static String generar(String nombreCalendario, List<EventoIcal> eventos, Instant ahora) {
        // StringBuilder: para construir textos largos pieza a pieza sin crear muchos String intermedios
        StringBuilder ics = new StringBuilder();
        linea(ics, "BEGIN:VCALENDAR");
        linea(ics, "VERSION:2.0");
        linea(ics, "PRODID:-//Fiore D'Amalfi//Prenotazioni//IT");
        linea(ics, "CALSCALE:GREGORIAN");
        linea(ics, "X-WR-CALNAME:" + escapar(nombreCalendario));

        String marca = MARCA_TIEMPO.format(ahora);
        for (EventoIcal e : eventos) {
            linea(ics, "BEGIN:VEVENT");
            linea(ics, "UID:" + e.uid());
            linea(ics, "DTSTAMP:" + marca);
            linea(ics, "DTSTART;VALUE=DATE:" + FECHA.format(e.inicio()));
            linea(ics, "DTEND;VALUE=DATE:" + FECHA.format(e.fin()));
            linea(ics, "SUMMARY:" + escapar(e.resumen()));
            linea(ics, "END:VEVENT");
        }
        linea(ics, "END:VCALENDAR");
        return ics.toString();
    }

    private static void linea(StringBuilder ics, String texto) {
        ics.append(texto).append(FIN_LINEA);
    }

    /** En iCal, la coma, el punto y coma y la barra invertida van precedidos de "\". */
    private static String escapar(String texto) {
        if (texto == null) {
            return "";
        }
        return texto.replace("\\", "\\\\").replace(";", "\\;").replace(",", "\\,").replace("\n", "\\n");
    }
}
