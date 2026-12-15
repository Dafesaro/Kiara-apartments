package it.fioredamalfi.backend.correo;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.web.util.HtmlUtils;

/**
 * "Correo falso": en vez de enviar, guarda cada email como un archivo .html.
 * Ábrelo con doble clic para ver exactamente cómo lo recibiría la persona.
 */
public class ArchivoEnvioCorreo implements EnvioCorreo {

    private static final DateTimeFormatter MARCA = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");

    private final Path carpeta;
    private final String remitente;
    // AtomicInteger: un contador seguro aunque dos hilos guarden emails a la vez
    private final AtomicInteger contador = new AtomicInteger();

    public ArchivoEnvioCorreo(Path carpeta, String remitente) {
        this.carpeta = carpeta;
        this.remitente = remitente;
    }

    @Override
    public void enviar(Correo correo) throws Exception {
        Files.createDirectories(carpeta);
        String nombre = MARCA.format(LocalDateTime.now()) + "-" + contador.incrementAndGet()
                + "_" + correo.para().replaceAll("[^A-Za-z0-9._-]", "_") + ".html";

        // Cabecera visible arriba del email, para saber de quién, a quién y con qué asunto
        String cabecera = """
                <div style="font-family:monospace;font-size:13px;background:#fff8dc;border:1px dashed #c9a227;\
                padding:12px 16px;margin:0 0 16px">
                <b>CORREO DE PRUEBA (no enviado)</b><br>
                De: %s<br>Para: %s<br>Responder a: %s<br>Asunto: %s
                </div>
                """.formatted(
                HtmlUtils.htmlEscape(remitente),
                HtmlUtils.htmlEscape(correo.para()),
                HtmlUtils.htmlEscape(correo.responderA() == null ? "-" : correo.responderA()),
                HtmlUtils.htmlEscape(correo.asunto()));

        Files.writeString(carpeta.resolve(nombre), cabecera + correo.html(), StandardCharsets.UTF_8);
    }
}
