package it.fioredamalfi.backend.correo;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * Configuración de los emails (prefijo fiore.correo).
 *
 * @param modo            DESACTIVADO, ARCHIVO (correo falso) o SMTP (envío real)
 * @param remitente       cuenta desde la que salen los emails, p. ej. fioredamalfi.prenotazioni@gmail.com
 * @param nombreRemitente nombre que ve quien lo recibe, p. ej. "Fiore D'Amalfi"
 * @param dueno           buzón donde llegan los avisos de nuevas reservas
 * @param carpeta         dónde se guardan los emails en modo ARCHIVO
 */
@ConfigurationProperties(prefix = "fiore.correo")
public record CorreoProperties(
        @DefaultValue("DESACTIVADO") ModoCorreo modo,
        @DefaultValue("") String remitente,
        @DefaultValue("Fiore D'Amalfi") String nombreRemitente,
        @DefaultValue("") String dueno,
        @DefaultValue("./correos-dev") String carpeta) {

    public enum ModoCorreo {
        DESACTIVADO, ARCHIVO, SMTP
    }
}
