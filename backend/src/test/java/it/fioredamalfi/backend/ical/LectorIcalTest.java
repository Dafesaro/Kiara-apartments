package it.fioredamalfi.backend.ical;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * Pruebas "unitarias": no arrancan Spring, solo prueban una clase. Son rapidísimas.
 */
class LectorIcalTest {

    @Test
    void leeEventosDeDiaCompletoComoLosDeAirbnb() {
        String ics = """
                BEGIN:VCALENDAR\r
                BEGIN:VEVENT\r
                DTEND;VALUE=DATE:20270111\r
                DTSTART;VALUE=DATE:20270108\r
                UID:abc@airbnb.com\r
                SUMMARY:Reserved\r
                END:VEVENT\r
                END:VCALENDAR\r
                """;

        List<EventoIcal> eventos = LectorIcal.leer(ics);

        assertThat(eventos).containsExactly(new EventoIcal(
                "abc@airbnb.com", LocalDate.of(2027, 1, 8), LocalDate.of(2027, 1, 11), "Reserved"));
    }

    @Test
    void uneLineasPartidasYAceptaFechaConHora() {
        String ics = """
                BEGIN:VCALENDAR
                BEGIN:VEVENT
                DTSTART:20270301T150000Z
                DTEND:20270303T100000Z
                UID:muy-largo-que-sigue
                 -en-la-linea-siguiente
                END:VEVENT
                END:VCALENDAR
                """;

        EventoIcal e = LectorIcal.leer(ics).get(0);

        assertThat(e.uid()).isEqualTo("muy-largo-que-sigue-en-la-linea-siguiente");
        assertThat(e.inicio()).isEqualTo(LocalDate.of(2027, 3, 1));
        assertThat(e.fin()).isEqualTo(LocalDate.of(2027, 3, 3));
    }

    @Test
    void sinFechaDeFinDuraUnDia() {
        String ics = "BEGIN:VEVENT\nDTSTART;VALUE=DATE:20270405\nEND:VEVENT\n";

        assertThat(LectorIcal.leer(ics).get(0).fin()).isEqualTo(LocalDate.of(2027, 4, 6));
    }

    @Test
    void descartaEventosSinFechaOConFechaRota() {
        String ics = """
                BEGIN:VEVENT
                SUMMARY:sin fechas
                END:VEVENT
                BEGIN:VEVENT
                DTSTART;VALUE=DATE:2027XX01
                END:VEVENT
                """;

        assertThat(LectorIcal.leer(ics)).isEmpty();
    }

    @Test
    void loQueGeneramosLoPodemosVolverALeer() {
        EventoIcal original = new EventoIcal("reserva-7@fioredamalfi",
                LocalDate.of(2027, 5, 1), LocalDate.of(2027, 5, 4), "Prenotazione diretta, Rosa");

        String ics = GeneradorIcal.generar("Prueba", List.of(original), Instant.parse("2026-12-15T10:00:00Z"));

        assertThat(ics).startsWith("BEGIN:VCALENDAR\r\n").endsWith("END:VCALENDAR\r\n");
        assertThat(ics).contains("DTSTART;VALUE=DATE:20270501\r\n");
        EventoIcal leido = LectorIcal.leer(ics).get(0);
        assertThat(leido.uid()).isEqualTo(original.uid());
        assertThat(leido.inicio()).isEqualTo(original.inicio());
        assertThat(leido.fin()).isEqualTo(original.fin());
    }
}
