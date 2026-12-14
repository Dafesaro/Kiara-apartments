package it.fioredamalfi.backend.apartamento;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;

import it.fioredamalfi.backend.error.ApiException;
import it.fioredamalfi.backend.reserva.ReservaRequest;
import it.fioredamalfi.backend.reserva.ReservaService;

/**
 * La configuración real de hoy: solo Rosa acepta reservas.
 *
 * "properties = ..." cambia una propiedad solo para esta clase de pruebas.
 */
@SpringBootTest(properties = "fiore.apartamentos.reservables=rosa")
@Transactional
class ApartamentoNoReservableTest {

    @Autowired ApartamentoService apartamentos;
    @Autowired ReservaService reservas;

    private static final LocalDate LLEGADA = LocalDate.now().plusDays(40);

    private static ReservaRequest pedido(String apartamento) {
        return new ReservaRequest(apartamento, LLEGADA, LLEGADA.plusDays(2),
                "Sara", "Russo", "sara@example.com", null, 2, null, null, true);
    }

    @Test
    void laListaIndicaCualEsReservable() {
        assertThat(apartamentos.listar())
                .extracting(ApartamentoResponse::slug, ApartamentoResponse::reservable)
                .containsExactlyInAnyOrder(
                        org.assertj.core.groups.Tuple.tuple("rosa", true),
                        org.assertj.core.groups.Tuple.tuple("zagara", false));
    }

    @Test
    void rosaSeReservaConNormalidad() {
        assertThat(reservas.crear(pedido("rosa")).ids()).hasSize(1);
    }

    @Test
    void zagaraYEntrambiSeRechazan() {
        for (String eleccion : new String[] {"zagara", "entrambi"}) {
            assertThatThrownBy(() -> reservas.crear(pedido(eleccion)))
                    .isInstanceOf(ApiException.class)
                    .hasMessageContaining("Zagara todavía no se puede reservar")
                    .extracting(e -> ((ApiException) e).getEstado())
                    .isEqualTo(HttpStatus.BAD_REQUEST);
        }
    }
}
