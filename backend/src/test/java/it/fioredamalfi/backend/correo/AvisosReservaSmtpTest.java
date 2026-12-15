package it.fioredamalfi.backend.correo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.util.Arrays;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.icegreen.greenmail.junit5.GreenMailExtension;
import com.icegreen.greenmail.util.GreenMailUtil;
import com.icegreen.greenmail.util.ServerSetupTest;

import it.fioredamalfi.backend.error.ApiException;
import it.fioredamalfi.backend.reserva.ReservaRepository;
import it.fioredamalfi.backend.reserva.ReservaRequest;
import it.fioredamalfi.backend.reserva.ReservaService;
import jakarta.mail.Address;
import jakarta.mail.Message;
import jakarta.mail.internet.MimeMessage;

/**
 * Prueba de punta a punta del envío real por SMTP.
 *
 * GreenMail arranca un servidor de correo de mentira en el puerto 3025; la aplicación le envía
 * los emails de verdad por SMTP y aquí comprobamos lo que llegó.
 *
 * Esta clase NO es @Transactional: los emails solo salen cuando la transacción se confirma (commit),
 * y en una prueba @Transactional nunca se confirma. Por eso limpiamos a mano en @AfterEach.
 */
@SpringBootTest(properties = {
        "fiore.correo.modo=SMTP",
        "fiore.correo.remitente=web@fioredamalfi.test",
        "fiore.correo.dueno=dueno@fioredamalfi.test",
        "spring.mail.host=localhost",
        "spring.mail.port=3025"
})
class AvisosReservaSmtpTest {

    @RegisterExtension
    static GreenMailExtension servidorCorreo = new GreenMailExtension(ServerSetupTest.SMTP);

    @Autowired ReservaService reservas;
    @Autowired ReservaRepository reservaRepository;

    // Fechas lejanas para no chocar con otras pruebas
    private static final LocalDate LLEGADA = LocalDate.now().plusDays(300);

    @AfterEach
    void limpiar() {
        reservaRepository.deleteAll();
    }

    private static String direcciones(Address[] direcciones) {
        return Arrays.toString(direcciones);
    }

    @Test
    void alReservarLleganLosDosEmails() throws Exception {
        reservas.crear(new ReservaRequest("rosa", LLEGADA, LLEGADA.plusDays(3),
                "Marco", "Esposito", "marco@example.com", "+39 333 0000000", 2, "Italia",
                "Arriviamo in treno", true, "en"));

        // Se envían en segundo plano: esperamos hasta 10 s a que lleguen 2
        assertThat(servidorCorreo.waitForIncomingEmail(10_000, 2)).isTrue();
        MimeMessage[] recibidos = servidorCorreo.getReceivedMessages();
        assertThat(recibidos).hasSize(2);

        MimeMessage alDueno = Arrays.stream(recibidos)
                .filter(m -> direccionesDe(m).contains("dueno@fioredamalfi.test")).findFirst().orElseThrow();
        MimeMessage alCliente = Arrays.stream(recibidos)
                .filter(m -> direccionesDe(m).contains("marco@example.com")).findFirst().orElseThrow();

        assertThat(direcciones(alDueno.getFrom())).contains("web@fioredamalfi.test", "Fiore D'Amalfi");
        assertThat(direcciones(alDueno.getReplyTo())).contains("marco@example.com");
        assertThat(alDueno.getSubject()).contains("Nuova richiesta", "Rosa", "Marco Esposito");
        assertThat(GreenMailUtil.getBody(alDueno)).contains("Arriviamo in treno");

        assertThat(direcciones(alCliente.getReplyTo())).contains("dueno@fioredamalfi.test");
        assertThat(alCliente.getSubject()).contains("We received your request");
    }

    @Test
    void siLaReservaFallaNoSaleNingunEmail() throws Exception {
        assertThatThrownBy(() -> reservas.crear(new ReservaRequest("rosa", LLEGADA, LLEGADA.plusDays(2),
                "Ana", "Sin", "ana@example.com", null, 7, null, null, true)))   // 7 huéspedes: no caben
                .isInstanceOf(ApiException.class);

        assertThat(servidorCorreo.waitForIncomingEmail(1_500, 1)).isFalse();
    }

    private static String direccionesDe(MimeMessage m) {
        try {
            return direcciones(m.getRecipients(Message.RecipientType.TO));
        } catch (Exception e) {
            return "";
        }
    }
}
