package it.fioredamalfi.backend.correo;

import java.nio.file.Path;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;

/**
 * Elige qué implementación de EnvioCorreo usa la aplicación, según fiore.correo.modo.
 *
 * @Configuration + @Bean: en vez de anotar una clase con @Service, aquí CREAMOS el objeto a mano
 * y se lo damos a Spring. Útil cuando hay que decidir cuál crear.
 */
@Configuration
public class CorreoConfig {

    private static final Logger log = LoggerFactory.getLogger(CorreoConfig.class);

    @Bean
    public EnvioCorreo envioCorreo(CorreoProperties config, ObjectProvider<JavaMailSender> mailSender) {
        return switch (config.modo()) {
            case SMTP -> {
                // Si falta configuración, mejor que la aplicación no arranque a que pierda avisos en silencio.
                if (config.remitente().isBlank() || config.dueno().isBlank()) {
                    throw new IllegalStateException(
                            "fiore.correo.modo=SMTP necesita fiore.correo.remitente y fiore.correo.dueno");
                }
                log.info("Correo: envío real por SMTP desde {}", config.remitente());
                yield new SmtpEnvioCorreo(mailSender.getObject(), config.remitente(), config.nombreRemitente());
            }
            case ARCHIVO -> {
                Path carpeta = Path.of(config.carpeta()).toAbsolutePath().normalize();
                log.info("Correo: modo PRUEBA, los emails se guardan en {}", carpeta);
                yield new ArchivoEnvioCorreo(carpeta, config.remitente().isBlank() ? "(remitente)" : config.remitente());
            }
            case DESACTIVADO -> {
                log.warn("Correo DESACTIVADO: no se avisará de las nuevas reservas (fiore.correo.modo).");
                yield correo -> { }; // lambda: una implementación de la interfaz que no hace nada
            }
        };
    }
}
