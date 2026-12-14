package it.fioredamalfi.backend.airbnb;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import it.fioredamalfi.backend.apartamento.Apartamento;
import it.fioredamalfi.backend.apartamento.ApartamentoRepository;
import it.fioredamalfi.backend.ical.EventoIcal;
import it.fioredamalfi.backend.ical.IcalProperties;
import it.fioredamalfi.backend.ical.LectorIcal;

/**
 * Descarga el calendario de Airbnb de cada apartamento y guarda sus fechas ocupadas.
 *
 * Se ejecuta sola gracias a @Scheduled (activado con @EnableScheduling en BackendApplication).
 */
@Component
public class SincronizacionAirbnb {

    // Logger: escribe mensajes en la consola del servidor (mejor que System.out.println).
    private static final Logger log = LoggerFactory.getLogger(SincronizacionAirbnb.class);

    /** Un calendario de Airbnb ocupa pocos KB; si llega algo enorme, algo va mal. */
    private static final int TAMANO_MAXIMO = 2 * 1024 * 1024;

    private final IcalProperties config;
    private final ApartamentoRepository apartamentos;
    private final BloqueoExternoService bloqueos;
    private final ResourceLoader recursos;
    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();

    public SincronizacionAirbnb(IcalProperties config, ApartamentoRepository apartamentos,
                                BloqueoExternoService bloqueos, ResourceLoader recursos) {
        this.config = config;
        this.apartamentos = apartamentos;
        this.bloqueos = bloqueos;
        this.recursos = recursos;
    }

    /**
     * Cada X minutos (fiore.ical.intervalo). La primera vez, 10 segundos después de arrancar.
     * fixedDelay: cuenta el tiempo desde que TERMINA la ejecución anterior (nunca se solapan).
     */
    @Scheduled(initialDelayString = "PT10S", fixedDelayString = "${fiore.ical.intervalo:PT30M}")
    public void sincronizarTodos() {
        for (Map.Entry<String, String> entrada : config.airbnb().entrySet()) {
            sincronizar(entrada.getKey(), entrada.getValue());
        }
    }

    /**
     * Sincroniza un apartamento. Si algo falla, NO se borran los bloqueos anteriores:
     * es más seguro mostrar fechas un poco desactualizadas que dejarlo todo libre.
     *
     * @return cuántos bloqueos se guardaron, o vacío si falló
     */
    public Optional<Integer> sincronizar(String slug, String url) {
        if (url == null || url.isBlank()) {
            return Optional.empty();
        }
        Optional<Apartamento> apartamento = apartamentos.findBySlug(slug);
        if (apartamento.isEmpty()) {
            log.warn("Airbnb: la configuración menciona el apartamento '{}', que no existe.", slug);
            return Optional.empty();
        }
        try {
            String texto = descargar(url);
            if (!texto.contains("BEGIN:VCALENDAR")) {
                log.warn("Airbnb ({}): la respuesta no parece un calendario iCal; se ignora.", slug);
                return Optional.empty();
            }
            List<EventoIcal> eventos = LectorIcal.leer(texto);
            int guardados = bloqueos.reemplazar(apartamento.get(), BloqueoExterno.ORIGEN_AIRBNB, eventos);
            log.info("Airbnb ({}): {} bloqueos sincronizados.", slug, guardados);
            return Optional.of(guardados);
        } catch (IOException | RuntimeException e) {
            // Nunca mostramos la URL en el log: contiene el código secreto de Airbnb.
            log.warn("Airbnb ({}): no se pudo sincronizar: {}", slug, e.getMessage());
            return Optional.empty();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // buena práctica: respetar la interrupción
            return Optional.empty();
        }
    }

    /**
     * http(s):// → se descarga de internet.
     * classpath: o file: → se lee de un archivo (lo usamos para los datos de ejemplo).
     */
    private String descargar(String url) throws IOException, InterruptedException {
        if (url.startsWith("http://") || url.startsWith("https://")) {
            HttpRequest peticion = HttpRequest.newBuilder(URI.create(url))
                    .timeout(Duration.ofSeconds(20))
                    .header("Accept", "text/calendar")
                    .GET()
                    .build();
            HttpResponse<byte[]> respuesta = http.send(peticion, HttpResponse.BodyHandlers.ofByteArray());
            if (respuesta.statusCode() != 200) {
                throw new IOException("respuesta HTTP " + respuesta.statusCode());
            }
            return comoTexto(respuesta.body());
        }
        Resource archivo = recursos.getResource(url);
        try (InputStream entrada = archivo.getInputStream()) { // try-with-resources: cierra el archivo solo
            return comoTexto(entrada.readNBytes(TAMANO_MAXIMO + 1));
        }
    }

    private static String comoTexto(byte[] datos) throws IOException {
        if (datos.length > TAMANO_MAXIMO) {
            throw new IOException("el calendario es demasiado grande");
        }
        return new String(datos, StandardCharsets.UTF_8);
    }
}
