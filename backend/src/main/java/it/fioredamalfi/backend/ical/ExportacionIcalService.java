package it.fioredamalfi.backend.ical;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import it.fioredamalfi.backend.apartamento.Apartamento;
import it.fioredamalfi.backend.apartamento.ApartamentoRepository;
import it.fioredamalfi.backend.error.ApiException;
import it.fioredamalfi.backend.reserva.EstadoReserva;
import it.fioredamalfi.backend.reserva.ReservaRepository;

/**
 * Genera el calendario .ics de un apartamento con las reservas hechas EN LA PÁGINA.
 *
 * No incluye los bloqueos que vinieron de Airbnb: devolvérselos a Airbnb no aporta nada
 * y podría crear un "eco" entre calendarios.
 *
 * Tampoco incluye datos del huésped (nombre, email...): solo fechas. Privacidad ante todo.
 */
@Service
public class ExportacionIcalService {

    private final ReservaRepository reservas;
    private final ApartamentoRepository apartamentos;
    private final Clock reloj;

    public ExportacionIcalService(ReservaRepository reservas, ApartamentoRepository apartamentos) {
        this.reservas = reservas;
        this.apartamentos = apartamentos;
        this.reloj = Clock.systemUTC();
    }

    @Transactional(readOnly = true)
    public String calendarioDe(String slug) {
        Apartamento apartamento = apartamentos.findBySlug(slug)
                .orElseThrow(() -> ApiException.noEncontrado("No existe el apartamento '" + slug + "'."));

        // Desde hace un mes hasta dentro de dos años: suficiente para Airbnb.
        LocalDate hoy = LocalDate.now(reloj);
        List<EventoIcal> eventos = reservas
                .buscarActivasEnRango(List.of(apartamento.getSlug()), hoy.minusMonths(1), hoy.plusYears(2),
                        EstadoReserva.CANCELADA)
                .stream()
                .map(r -> new EventoIcal(
                        "reserva-" + r.getId() + "@fioredamalfi",
                        r.getCheckIn(), r.getCheckOut(),
                        "Prenotazione diretta - Fiore D'Amalfi"))
                .toList();

        return GeneradorIcal.generar("Fiore D'Amalfi - " + apartamento.getNombre(), eventos, reloj.instant());
    }
}
