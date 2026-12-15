package it.fioredamalfi.backend.correo;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import it.fioredamalfi.backend.reserva.ReservaCreadaEvent;

/**
 * Envía los dos emails cuando se crea una reserva: aviso al dueño y confirmación al cliente.
 *
 * @TransactionalEventListener(AFTER_COMMIT): solo se ejecuta si la reserva se guardó de verdad.
 *   (Si la transacción falla, no sale ningún email de una reserva que no existe.)
 * @Async: se ejecuta en otro hilo. El cliente recibe su respuesta al instante,
 *   sin esperar a que el servidor de correo conteste.
 */
@Component
public class AvisosReserva {

    private static final Logger log = LoggerFactory.getLogger(AvisosReserva.class);

    private final EnvioCorreo envio;
    private final CorreoProperties config;

    public AvisosReserva(EnvioCorreo envio, CorreoProperties config) {
        this.envio = envio;
        this.config = config;
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void alCrearReserva(ReservaCreadaEvent reserva) {
        if (config.modo() == CorreoProperties.ModoCorreo.DESACTIVADO) {
            return;
        }
        // Cada email por separado: si falla uno, el otro se intenta igual.
        enviar("aviso al dueño", PlantillasCorreo.avisoAlDueno(reserva, config.dueno()), reserva);
        enviar("confirmación al cliente", PlantillasCorreo.confirmacionAlCliente(reserva, config.dueno()), reserva);
    }

    private void enviar(String que, Correo correo, ReservaCreadaEvent reserva) {
        try {
            envio.enviar(correo);
            log.info("Email enviado ({}) para la reserva {}", que, reserva.ids());
        } catch (Exception e) {
            // La reserva ya está guardada: un fallo de email no debe perderla. Queda en el log.
            log.error("No se pudo enviar el email ({}) de la reserva {}: {}", que, reserva.ids(), e.getMessage());
        }
    }
}
