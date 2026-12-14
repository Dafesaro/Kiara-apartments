package it.fioredamalfi.backend.disponibilidad;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import it.fioredamalfi.backend.error.ApiException;
import it.fioredamalfi.backend.reserva.ReservaRequest;
import it.fioredamalfi.backend.reserva.ReservaService;

@SpringBootTest
@Transactional
class DisponibilidadServiceTest {

    @Autowired
    DisponibilidadService disponibilidad;

    @Autowired
    ReservaService reservas;

    private static final LocalDate HOY = LocalDate.now();
    private static final LocalDate DIA_10 = HOY.plusDays(30);

    private void reservar(String apartamento, LocalDate entrada, LocalDate salida) {
        reservas.crear(new ReservaRequest(apartamento, entrada, salida,
                "Luca", "Bianchi", "luca@example.com", null, 2, null, null, true));
    }

    @Test
    void sinReservasNoHayNochesOcupadas() {
        DisponibilidadResponse r = disponibilidad.consultar("rosa", HOY, HOY.plusMonths(3));

        assertThat(r.nochesOcupadas()).isEmpty();
    }

    @Test
    void marcaLasNochesSinIncluirElDiaDeSalida() {
        reservar("rosa", DIA_10, DIA_10.plusDays(3));

        DisponibilidadResponse r = disponibilidad.consultar("rosa", HOY, HOY.plusMonths(3));

        assertThat(r.nochesOcupadas())
                .containsExactly(DIA_10, DIA_10.plusDays(1), DIA_10.plusDays(2));
    }

    @Test
    void cadaApartamentoTieneSuCalendario() {
        reservar("rosa", DIA_10, DIA_10.plusDays(2));

        assertThat(disponibilidad.consultar("zagara", HOY, HOY.plusMonths(3)).nochesOcupadas()).isEmpty();
    }

    @Test
    void entrambiJuntaLasNochesDeLosDos() {
        reservar("rosa", DIA_10, DIA_10.plusDays(1));
        reservar("zagara", DIA_10.plusDays(5), DIA_10.plusDays(6));

        DisponibilidadResponse r = disponibilidad.consultar("Entrambi", HOY, HOY.plusMonths(3));

        assertThat(r.nochesOcupadas()).containsExactly(DIA_10, DIA_10.plusDays(5));
    }

    @Test
    void recortaAlRangoPedido() {
        reservar("rosa", DIA_10, DIA_10.plusDays(4));

        DisponibilidadResponse r = disponibilidad.consultar("rosa", DIA_10.plusDays(2), DIA_10.plusDays(10));

        assertThat(r.nochesOcupadas()).containsExactly(DIA_10.plusDays(2), DIA_10.plusDays(3));
    }

    @Test
    void rechazaApartamentoInexistente() {
        assertThatThrownBy(() -> disponibilidad.consultar("girasole", HOY, HOY.plusDays(10)))
                .isInstanceOf(ApiException.class);
    }
}
