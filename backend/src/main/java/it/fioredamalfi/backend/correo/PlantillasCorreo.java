package it.fioredamalfi.backend.correo;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import org.springframework.web.util.HtmlUtils;

import it.fioredamalfi.backend.reserva.ReservaCreadaEvent;

/**
 * Textos de los emails.
 *
 * MUY IMPORTANTE: todo lo que escribe el cliente (nombre, mensaje...) pasa por esc() antes de
 * meterse en el HTML. Si no, alguien podría escribir código HTML en su nombre y "inyectarlo"
 * en el email del dueño.
 */
public final class PlantillasCorreo {

    private static final String WHATSAPP = "https://wa.me/393922116141";
    private static final String AZUL = "#00386b";
    private static final String DORADO = "#f0c040";

    private PlantillasCorreo() {
    }

    // ── Email para el DUEÑO (en italiano) ──

    public static Correo avisoAlDueno(ReservaCreadaEvent r, String dueno) {
        String apartamentos = String.join(" + ", r.apartamentos());
        String asunto = "Nuova richiesta: " + apartamentos + ", " + fecha(r.checkIn(), Locale.ITALIAN)
                + " → " + fecha(r.checkOut(), Locale.ITALIAN)
                + " (" + unaLinea(r.nombre() + " " + r.apellido()) + ")";

        String filas = fila("Appartamento", apartamentos)
                + fila("Arrivo", fecha(r.checkIn(), Locale.ITALIAN))
                + fila("Partenza", fecha(r.checkOut(), Locale.ITALIAN))
                + fila("Notti", String.valueOf(r.noches()))
                + fila("Ospiti", String.valueOf(r.huespedes()))
                + fila("Nome", r.nombre() + " " + r.apellido())
                + fila("Email", r.email())
                + fila("Telefono", r.telefono())
                + fila("Nazione", r.pais())
                + fila("Lingua", "en".equals(r.idioma()) ? "Inglese" : "Italiano")
                + fila("N. richiesta", r.ids().toString());

        String mensaje = (r.mensaje() == null) ? ""
                : "<p style=\"margin:24px 0 6px;font-weight:bold\">Messaggio del cliente:</p>"
                + "<blockquote style=\"margin:0;padding:12px 16px;background:#f6f6f6;border-left:4px solid "
                + DORADO + ";white-space:pre-wrap\">" + esc(r.mensaje()) + "</blockquote>";

        String cuerpo = """
                <h2 style="color:%s;margin:0 0 4px">Nuova richiesta di prenotazione</h2>
                <p style="margin:0 0 20px;color:#666">Stato: <b>in attesa</b> — le date sono già bloccate sul sito.</p>
                <table style="border-collapse:collapse;width:100%%">%s</table>
                %s
                <p style="margin:24px 0 0;color:#666;font-size:13px">
                  Rispondi a questa email per scrivere direttamente a %s.<br>
                  Ricorda di chiedere l'acconto del 30%% per confermare.
                </p>
                """.formatted(AZUL, filas, mensaje, esc(r.nombre()));

        // Responder a = el cliente: así el dueño le contesta con un clic
        return new Correo(dueno, r.email(), asunto, marco(cuerpo));
    }

    // ── Email para el CLIENTE (italiano o inglés) ──

    public static Correo confirmacionAlCliente(ReservaCreadaEvent r, String responderA) {
        boolean ingles = "en".equals(r.idioma());
        Locale idioma = ingles ? Locale.ENGLISH : Locale.ITALIAN;
        String apartamentos = String.join(" + ", r.apartamentos());

        String asunto = ingles
                ? "We received your request — Fiore D'Amalfi"
                : "Abbiamo ricevuto la tua richiesta — Fiore D'Amalfi";

        String resumen = fila(ingles ? "Apartment" : "Appartamento", apartamentos)
                + fila(ingles ? "Check-in" : "Arrivo", fecha(r.checkIn(), idioma))
                + fila(ingles ? "Check-out" : "Partenza", fecha(r.checkOut(), idioma))
                + fila(ingles ? "Nights" : "Notti", String.valueOf(r.noches()))
                + fila(ingles ? "Guests" : "Ospiti", String.valueOf(r.huespedes()));

        String cuerpo = ingles ? """
                <h2 style="color:%s;margin:0 0 12px">Thank you, %s!</h2>
                <p>We have received your booking request. <b>It is not confirmed yet</b>:
                   we will get back to you within 24 hours.</p>
                <table style="border-collapse:collapse;width:100%%;margin:20px 0">%s</table>
                <p>To confirm the booking, a 30%% deposit is required (bank transfer or PayPal).
                   The remaining balance is paid on arrival.</p>
                <p>Questions? Just reply to this email or <a href="%s" style="color:%s">write to us on WhatsApp</a>.</p>
                <p style="margin-top:28px">See you soon in Pogerola!<br><i>Fiore D'Amalfi</i></p>
                """ : """
                <h2 style="color:%s;margin:0 0 12px">Grazie, %s!</h2>
                <p>Abbiamo ricevuto la tua richiesta di prenotazione. <b>Non è ancora confermata</b>:
                   ti risponderemo entro 24 ore.</p>
                <table style="border-collapse:collapse;width:100%%;margin:20px 0">%s</table>
                <p>Per confermare la prenotazione è richiesto un acconto del 30%% (bonifico bancario o PayPal).
                   Il saldo restante verrà effettuato all'arrivo.</p>
                <p>Domande? Rispondi a questa email o <a href="%s" style="color:%s">scrivici su WhatsApp</a>.</p>
                <p style="margin-top:28px">Ci vediamo presto a Pogerola!<br><i>Fiore D'Amalfi</i></p>
                """;
        cuerpo = cuerpo.formatted(AZUL, esc(r.nombre()), resumen, WHATSAPP, AZUL);

        // Responder a = el dueño: si el cliente contesta, le llega a él
        return new Correo(r.email(), responderA, asunto, marco(cuerpo));
    }

    // ── Piezas comunes ──

    /** Envuelve el contenido con la cabecera y el pie de Fiore D'Amalfi. */
    private static String marco(String contenido) {
        return """
                <!DOCTYPE html>
                <html><head><meta charset="UTF-8"></head>
                <body style="margin:0;padding:24px;background:#f4f1ea;font-family:Arial,Helvetica,sans-serif;\
                color:#1a3a5c;font-size:15px;line-height:1.6">
                <div style="max-width:560px;margin:0 auto;background:#fff;border-radius:8px;overflow:hidden">
                  <div style="background:%s;color:#fff;padding:20px 28px;font-family:Georgia,serif;font-size:22px">
                    Fiore D'Amalfi <span style="color:%s;font-size:13px;letter-spacing:2px">· POGEROLA</span>
                  </div>
                  <div style="padding:28px">%s</div>
                </div>
                </body></html>
                """.formatted(AZUL, DORADO, contenido);
    }

    /** Una fila "etiqueta | valor" de la tabla. Los valores vacíos se muestran como "—". */
    private static String fila(String etiqueta, String valor) {
        String texto = (valor == null || valor.isBlank()) ? "—" : esc(valor);
        return "<tr><td style=\"padding:6px 12px 6px 0;color:#888;white-space:nowrap;vertical-align:top\">"
                + etiqueta + "</td><td style=\"padding:6px 0;font-weight:bold\">" + texto + "</td></tr>";
    }

    /** "18 gennaio 2027" / "18 January 2027" */
    private static String fecha(LocalDate fecha, Locale idioma) {
        return fecha.format(DateTimeFormatter.ofPattern("d MMMM yyyy", idioma));
    }

    /** El asunto es una cabecera del email: un salto de línea ahí podría colar cabeceras falsas. */
    private static String unaLinea(String texto) {
        return texto.replaceAll("[\\r\\n\\t]+", " ").strip();
    }

    /** Escapa < > & " ' para que el texto del cliente no se interprete como HTML. */
    private static String esc(String texto) {
        return texto == null ? "" : HtmlUtils.htmlEscape(texto);
    }
}
