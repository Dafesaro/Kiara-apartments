package it.fioredamalfi.backend.airbnb;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;

import it.fioredamalfi.backend.apartamento.Apartamento;
import it.fioredamalfi.backend.apartamento.ApartamentoRepository;
import it.fioredamalfi.backend.disponibilidad.DisponibilidadService;
import it.fioredamalfi.backend.error.ApiException;
import it.fioredamalfi.backend.ical.EventoIcal;
import it.fioredamalfi.backend.ical.ExportacionIcalController;
import it.fioredamalfi.backend.ical.ExportacionIcalService;
import it.fioredamalfi.backend.ical.IcalProperties;
import it.fioredamalfi.backend.reserva.ReservaRequest;
import it.fioredamalfi.backend.reserva.ReservaService;

@SpringBootTest
@Transactional
class SincronizacionAirbnbTest {

    private static final String EJEMPLO_ROSA = "classpath:ical-ejemplo/rosa-airbnb.ics";

    @Autowired SincronizacionAirbnb sincronizacion;
    @Autowired BloqueoExternoService bloqueoService;
    @Autowired BloqueoExternoRepository bloqueos;
    @Autowired ApartamentoRepository apartamentos;
    @Autowired DisponibilidadService disponibilidad;
    @Autowired ReservaService reservas;
    @Autowired ExportacionIcalService exportacion;

    private Apartamento rosa() {
        return apartamentos.findBySlug("rosa").orElseThrow();
    }

    private static ReservaRequest pedido(String apartamento, LocalDate entrada, LocalDate salida) {
        return new ReservaRequest(apartamento, entrada, salida,
                "Anna", "Verdi", "anna@example.com", null, 2, null, null, true);
    }

    // ── Importar desde Airbnb ──

    @Test
    void importaLosBloqueosDelCalendarioDeEjemplo() {
        assertThat(sincronizacion.sincronizar("rosa", EJEMPLO_ROSA)).contains(2);

        List<BloqueoExterno> guardados = bloqueos.findByApartamentoAndOrigen(rosa(), BloqueoExterno.ORIGEN_AIRBNB);
        assertThat(guardados).extracting(BloqueoExterno::getInicio)
                .containsExactlyInAnyOrder(LocalDate.of(2027, 1, 8), LocalDate.of(2027, 1, 22));
    }

    @Test
    void sincronizarDosVecesNoDuplica() {
        sincronizacion.sincronizar("rosa", EJEMPLO_ROSA);
        sincronizacion.sincronizar("rosa", EJEMPLO_ROSA);

        assertThat(bloqueos.findByApartamentoAndOrigen(rosa(), BloqueoExterno.ORIGEN_AIRBNB)).hasSize(2);
    }

    @Test
    void siLaDescargaFallaSeConservanLosBloqueosAnteriores() {
        sincronizacion.sincronizar("rosa", EJEMPLO_ROSA);

        assertThat(sincronizacion.sincronizar("rosa", "classpath:no-existe.ics")).isEmpty();
        assertThat(bloqueos.findByApartamentoAndOrigen(rosa(), BloqueoExterno.ORIGEN_AIRBNB)).hasSize(2);
    }

    // ── Los bloqueos de Airbnb cuentan como ocupado ──

    @Test
    void elCalendarioMuestraLasNochesDeAirbnb() {
        LocalDate llegada = LocalDate.now().plusDays(20);
        bloqueoService.reemplazar(rosa(), BloqueoExterno.ORIGEN_AIRBNB,
                List.of(new EventoIcal("x", llegada, llegada.plusDays(2), "Reserved")));

        assertThat(disponibilidad.consultar("rosa", LocalDate.now(), LocalDate.now().plusMonths(2)).nochesOcupadas())
                .containsExactly(llegada, llegada.plusDays(1));
    }

    @Test
    void noSePuedeReservarEnFechasOcupadasEnAirbnb() {
        LocalDate llegada = LocalDate.now().plusDays(20);
        bloqueoService.reemplazar(rosa(), BloqueoExterno.ORIGEN_AIRBNB,
                List.of(new EventoIcal("x", llegada, llegada.plusDays(3), "Reserved")));

        assertThatThrownBy(() -> reservas.crear(pedido("rosa", llegada.plusDays(1), llegada.plusDays(5))))
                .isInstanceOf(ApiException.class)
                .extracting(e -> ((ApiException) e).getEstado())
                .isEqualTo(HttpStatus.CONFLICT);
        // y salir el día en que llega el huésped de Airbnb sí se puede
        assertThat(reservas.crear(pedido("rosa", llegada.minusDays(2), llegada)).ids()).hasSize(1);
    }

    // ── Exportar hacia Airbnb ──

    private ExportacionIcalController controladorConToken(String token) {
        return new ExportacionIcalController(exportacion,
                new IcalProperties(Map.of(), token, Duration.ofMinutes(30)));
    }

    @Test
    void exportaLasReservasDeLaPaginaSinDatosPersonales() {
        LocalDate llegada = LocalDate.now().plusDays(10);
        reservas.crear(pedido("rosa", llegada, llegada.plusDays(2)));

        var respuesta = controladorConToken("secreto").exportar("rosa", "secreto");

        assertThat(respuesta.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(respuesta.getHeaders().getContentType().toString()).startsWith("text/calendar");
        String ics = respuesta.getBody();
        assertThat(ics).contains("DTSTART;VALUE=DATE:" + llegada.toString().replace("-", ""));
        assertThat(ics).doesNotContain("Anna").doesNotContain("anna@example.com");
    }

    @Test
    void sinElTokenCorrectoNoExporta() {
        assertThat(controladorConToken("secreto").exportar("rosa", "otro").getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(controladorConToken("secreto").exportar("rosa", null).getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
        // sin token configurado, la exportación está apagada
        assertThat(controladorConToken("").exportar("rosa", "").getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void noReexportaLosBloqueosQueVinieronDeAirbnb() {
        sincronizacion.sincronizar("rosa", EJEMPLO_ROSA);

        String ics = controladorConToken("secreto").exportar("rosa", "secreto").getBody();

        assertThat(ics).doesNotContain("BEGIN:VEVENT");
    }
}
