package it.fioredamalfi.backend.ical;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Lee un archivo iCal (.ics) y extrae sus eventos.
 *
 * Un .ics es texto plano, por ejemplo:
 *
 *   BEGIN:VCALENDAR
 *   BEGIN:VEVENT
 *   DTSTART;VALUE=DATE:20270120
 *   DTEND;VALUE=DATE:20270124
 *   UID:abc123@airbnb.com
 *   SUMMARY:Reserved
 *   END:VEVENT
 *   END:VCALENDAR
 *
 * Cada línea es "NOMBRE;parámetros:valor". Solo nos interesan las fechas y el UID.
 * Lo escribimos nosotros (en vez de usar una librería) porque el formato de Airbnb es sencillo
 * y así se entiende cómo funciona.
 */
public final class LectorIcal {

    private static final DateTimeFormatter FECHA = DateTimeFormatter.BASIC_ISO_DATE; // 20270120

    private LectorIcal() {
    }

    public static List<EventoIcal> leer(String texto) {
        List<EventoIcal> eventos = new ArrayList<>();

        String uid = null;
        String resumen = null;
        LocalDate inicio = null;
        LocalDate fin = null;
        boolean dentroDeEvento = false;

        for (String linea : desplegarLineas(texto)) {
            if (linea.equals("BEGIN:VEVENT")) {
                dentroDeEvento = true;
                uid = null;
                resumen = null;
                inicio = null;
                fin = null;
                continue;
            }
            if (linea.equals("END:VEVENT")) {
                if (inicio != null) {
                    // Si no trae fin, un evento de día completo dura un día.
                    LocalDate salida = (fin != null && fin.isAfter(inicio)) ? fin : inicio.plusDays(1);
                    eventos.add(new EventoIcal(uid, inicio, salida, resumen));
                }
                dentroDeEvento = false;
                continue;
            }
            if (!dentroDeEvento) {
                continue;
            }

            int dosPuntos = linea.indexOf(':');
            if (dosPuntos < 0) {
                continue;
            }
            // "DTSTART;VALUE=DATE" → nombre "DTSTART" (los parámetros tras ';' no nos importan)
            String nombre = linea.substring(0, dosPuntos).split(";", 2)[0].toUpperCase();
            String valor = linea.substring(dosPuntos + 1).trim();

            switch (nombre) {
                case "DTSTART" -> inicio = leerFecha(valor);
                case "DTEND" -> fin = leerFecha(valor);
                case "UID" -> uid = valor;
                case "SUMMARY" -> resumen = valor;
                default -> { /* otras propiedades: se ignoran */ }
            }
        }
        return eventos;
    }

    /**
     * Acepta "20270120" (día completo) y "20270120T150000Z" (fecha y hora): nos quedamos con el día.
     */
    private static LocalDate leerFecha(String valor) {
        if (valor.length() < 8) {
            return null;
        }
        try {
            return LocalDate.parse(valor.substring(0, 8), FECHA);
        } catch (DateTimeParseException e) {
            return null; // fecha rota: el evento se descarta
        }
    }

    /**
     * En iCal, una línea larga se puede partir en varias: las de continuación empiezan
     * con un espacio o tabulador. Aquí las volvemos a unir.
     */
    private static List<String> desplegarLineas(String texto) {
        List<String> lineas = new ArrayList<>();
        for (String linea : texto.split("\r?\n")) {
            boolean esContinuacion = (linea.startsWith(" ") || linea.startsWith("\t")) && !lineas.isEmpty();
            if (esContinuacion) {
                int ultima = lineas.size() - 1;
                lineas.set(ultima, lineas.get(ultima) + linea.substring(1));
            } else {
                lineas.add(linea.trim());
            }
        }
        return lineas;
    }
}
