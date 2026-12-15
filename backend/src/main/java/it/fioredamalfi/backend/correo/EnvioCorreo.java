package it.fioredamalfi.backend.correo;

/**
 * "Algo que sabe enviar un correo". Es una interfaz: dice QUÉ se hace, no CÓMO.
 *
 * Implementaciones:
 *   - SmtpEnvioCorreo     → lo envía de verdad (Gmail, Brevo...)
 *   - ArchivoEnvioCorreo  → lo guarda como .html en una carpeta (correo falso para probar)
 *   - (desactivado)       → no hace nada
 *
 * El resto del código solo conoce esta interfaz, así que cambiar de una a otra
 * es cuestión de configuración. Esto es polimorfismo.
 */
public interface EnvioCorreo {

    void enviar(Correo correo) throws Exception;
}
