package it.fioredamalfi.backend.correo;

/**
 * Un email listo para enviar.
 *
 * @param para       destinatario
 * @param responderA a quién llega la respuesta si se pulsa "Responder" (puede ser null)
 * @param asunto     asunto
 * @param html       cuerpo en HTML
 */
public record Correo(String para, String responderA, String asunto, String html) {
}
