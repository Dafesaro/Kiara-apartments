package it.fioredamalfi.backend.reserva;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;

import it.fioredamalfi.backend.error.ApiException;

/**
 * Pruebas del servicio de reservas.
 *
 * @SpringBootTest arranca la aplicación entera (con la BD en memoria de src/test/resources).
 * @Transactional en una prueba: al terminar cada test se deshace todo, así cada uno empieza limpio.
 *
 * Cada método @Test sigue el patrón: preparar → ejecutar → comprobar.
 */
@SpringBootTest
@Transactional
class ReservaServiceTest {

    @Autowired
    ReservaService servicio;

    private static final LocalDate DIA_10 = LocalDate.now().plusDays(30);
    private static final LocalDate DIA_12 = DIA_10.plusDays(2);
    private static final LocalDate DIA_14 = DIA_10.plusDays(4);

    /** Crea un pedido válido; cada prueba cambia solo lo que le interesa. */
    private static ReservaRequest pedido(String apartamento, LocalDate entrada, LocalDate salida, int huespedes) {
        return new ReservaRequest(apartamento, entrada, salida,
                "Giulia", "Rossi", "giulia@example.com", "+39 333 0000000",
                huespedes, "Italia", "Arriviamo tardi", true);
    }

    @Test
    void creaUnaReservaPendiente() {
        ReservaCreadaResponse r = servicio.crear(pedido("rosa", DIA_10, DIA_12, 2));

        assertThat(r.ids()).hasSize(1);
        assertThat(r.apartamentos()).containsExactly("Rosa");
        assertThat(r.noches()).isEqualTo(2);
        assertThat(r.estado()).isEqualTo(EstadoReserva.PENDIENTE);
    }

    @Test
    void rechazaFechasQueSeSolapan() {
        servicio.crear(pedido("rosa", DIA_10, DIA_14, 2));

        assertThatThrownBy(() -> servicio.crear(pedido("rosa", DIA_12, DIA_14.plusDays(2), 2)))
                .isInstanceOf(ApiException.class)
                .extracting(e -> ((ApiException) e).getEstado())
                .isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void permiteEntrarElMismoDiaQueOtroSale() {
        servicio.crear(pedido("rosa", DIA_10, DIA_12, 2));

        ReservaCreadaResponse r = servicio.crear(pedido("rosa", DIA_12, DIA_14, 2));

        assertThat(r.ids()).hasSize(1);
    }

    @Test
    void otroApartamentoNoSeVeAfectado() {
        servicio.crear(pedido("rosa", DIA_10, DIA_14, 2));

        ReservaCreadaResponse r = servicio.crear(pedido("zagara", DIA_10, DIA_14, 5));

        assertThat(r.apartamentos()).containsExactly("Zagara");
    }

    @Test
    void entrambiReservaLosDosYLosBloquea() {
        ReservaCreadaResponse r = servicio.crear(pedido("Entrambi", DIA_10, DIA_12, 8));

        assertThat(r.ids()).hasSize(2);
        assertThat(r.apartamentos()).containsExactlyInAnyOrder("Rosa", "Zagara");
        assertThatThrownBy(() -> servicio.crear(pedido("zagara", DIA_10, DIA_12, 2)))
                .isInstanceOf(ApiException.class);
    }

    @Test
    void rechazaMasHuespedesQueLaCapacidad() {
        assertThatThrownBy(() -> servicio.crear(pedido("rosa", DIA_10, DIA_12, 4)))
                .isInstanceOf(ApiException.class)
                .hasMessageContaining("Máximo 3");
    }

    @Test
    void rechazaSalidaAntesOIgualALlegada() {
        assertThatThrownBy(() -> servicio.crear(pedido("rosa", DIA_12, DIA_12, 2)))
                .isInstanceOf(ApiException.class)
                .extracting(e -> ((ApiException) e).getEstado())
                .isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void rechazaApartamentoInexistente() {
        assertThatThrownBy(() -> servicio.crear(pedido("girasole", DIA_10, DIA_12, 2)))
                .isInstanceOf(ApiException.class)
                .extracting(e -> ((ApiException) e).getEstado())
                .isEqualTo(HttpStatus.NOT_FOUND);
    }
}
