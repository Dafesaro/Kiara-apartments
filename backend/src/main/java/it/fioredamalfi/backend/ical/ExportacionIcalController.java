package it.fioredamalfi.backend.ical;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * GET /ical/rosa.ics?token=XXXX → calendario de Rosa para que Airbnb lo importe.
 *
 * Sin el token correcto responde 404 (como si no existiera), para no dar pistas.
 */
@RestController
public class ExportacionIcalController {

    private static final MediaType TEXT_CALENDAR = new MediaType("text", "calendar", StandardCharsets.UTF_8);

    private final ExportacionIcalService servicio;
    private final IcalProperties config;

    public ExportacionIcalController(ExportacionIcalService servicio, IcalProperties config) {
        this.servicio = servicio;
        this.config = config;
    }

    @GetMapping("/ical/{apartamento}.ics")
    public ResponseEntity<String> exportar(@PathVariable String apartamento,
                                           @RequestParam(required = false) String token) {
        if (!tokenValido(token)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return ResponseEntity.ok()
                .contentType(TEXT_CALENDAR)
                .body(servicio.calendarioDe(apartamento));
    }

    /**
     * Compara el token en "tiempo constante" (MessageDigest.isEqual): tarda lo mismo acierte o no,
     * así nadie puede adivinarlo letra a letra midiendo cuánto tarda la respuesta.
     */
    private boolean tokenValido(String recibido) {
        String esperado = config.exportToken();
        if (esperado == null || esperado.isBlank() || recibido == null) {
            return false; // sin token configurado, la exportación está apagada
        }
        return MessageDigest.isEqual(
                esperado.getBytes(StandardCharsets.UTF_8),
                recibido.getBytes(StandardCharsets.UTF_8));
    }
}
