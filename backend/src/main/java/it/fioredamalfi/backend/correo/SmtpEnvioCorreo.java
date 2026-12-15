package it.fioredamalfi.backend.correo;

import java.nio.charset.StandardCharsets;

import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;

import jakarta.mail.internet.MimeMessage;

/**
 * Envía el email de verdad por SMTP.
 *
 * JavaMailSender lo crea Spring Boot a partir de spring.mail.host, spring.mail.username, etc.
 */
public class SmtpEnvioCorreo implements EnvioCorreo {

    private final JavaMailSender mailSender;
    private final String remitente;
    private final String nombreRemitente;

    public SmtpEnvioCorreo(JavaMailSender mailSender, String remitente, String nombreRemitente) {
        this.mailSender = mailSender;
        this.remitente = remitente;
        this.nombreRemitente = nombreRemitente;
    }

    @Override
    public void enviar(Correo correo) throws Exception {
        MimeMessage mensaje = mailSender.createMimeMessage();
        // MimeMessageHelper simplifica rellenar el mensaje; "true" en setText = el cuerpo es HTML
        MimeMessageHelper ayuda = new MimeMessageHelper(mensaje, StandardCharsets.UTF_8.name());
        ayuda.setFrom(remitente, nombreRemitente);
        ayuda.setTo(correo.para());
        if (correo.responderA() != null && !correo.responderA().isBlank()) {
            ayuda.setReplyTo(correo.responderA());
        }
        ayuda.setSubject(correo.asunto());
        ayuda.setText(correo.html(), true);
        mailSender.send(mensaje);
    }
}
