package it.fioredamalfi.backend.ical;

import java.time.Duration;
import java.util.Map;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * Configuración de los calendarios, leída de application.properties o de variables de entorno.
 *
 * @ConfigurationProperties(prefix = "fiore.ical") toma todas las propiedades que empiezan así:
 *
 *   fiore.ical.airbnb.rosa=https://www.airbnb.com/calendar/ical/....ics?s=...
 *   fiore.ical.airbnb.zagara=...
 *   fiore.ical.export-token=un-codigo-largo-y-secreto
 *   fiore.ical.intervalo=PT30M
 *
 * @param airbnb       enlace de exportación de Airbnb por apartamento (slug → URL). Secreto.
 * @param exportToken  código que Airbnb debe enviar para leer nuestro calendario. Vacío = exportación apagada.
 * @param intervalo    cada cuánto se descarga Airbnb (formato ISO-8601: PT30M = 30 minutos).
 */
@ConfigurationProperties(prefix = "fiore.ical")
public record IcalProperties(
        @DefaultValue Map<String, String> airbnb,
        @DefaultValue("") String exportToken,
        @DefaultValue("PT30M") Duration intervalo) {
}
