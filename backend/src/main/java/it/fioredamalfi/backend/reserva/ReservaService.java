package it.fioredamalfi.backend.reserva;

import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import it.fioredamalfi.backend.airbnb.BloqueoExternoRepository;
import it.fioredamalfi.backend.apartamento.Apartamento;
import it.fioredamalfi.backend.apartamento.ApartamentoRepository;
import it.fioredamalfi.backend.apartamento.ApartamentosProperties;
import it.fioredamalfi.backend.apartamento.Seleccion;
import it.fioredamalfi.backend.error.ApiException;

/**
 * Reglas de negocio de las reservas.
 */
@Service
public class ReservaService {

    private final ReservaRepository reservas;
    private final BloqueoExternoRepository bloqueos;
    private final ApartamentoRepository apartamentos;
    private final ApartamentosProperties config;
    private final ApplicationEventPublisher eventos;

    public ReservaService(ReservaRepository reservas, BloqueoExternoRepository bloqueos,
                          ApartamentoRepository apartamentos, ApartamentosProperties config,
                          ApplicationEventPublisher eventos) {
        this.reservas = reservas;
        this.bloqueos = bloqueos;
        this.apartamentos = apartamentos;
        this.config = config;
        this.eventos = eventos;
    }

    /**
     * Crea la solicitud de reserva si todo es correcto.
     *
     * @Transactional: todo lo de este método ocurre "de una vez". Si algo falla a mitad
     * (p. ej. con "entrambi", Rosa libre pero Zagara ocupada), no se guarda nada.
     */
    @Transactional
    public ReservaCreadaResponse crear(ReservaRequest pedido) {
        // 1. Fechas coherentes
        if (!pedido.checkOut().isAfter(pedido.checkIn())) {
            throw ApiException.solicitudInvalida("La fecha de salida debe ser posterior a la de llegada.");
        }

        // 2. ¿Qué apartamentos? (bloqueados hasta el final para evitar reservas dobles simultáneas)
        List<String> slugs = Seleccion.slugs(pedido.apartamento());
        List<Apartamento> elegidos = apartamentos.bloquearPorSlugs(slugs);
        if (elegidos.size() != slugs.size()) {
            throw ApiException.noEncontrado("No existe el apartamento '" + pedido.apartamento() + "'.");
        }

        // 2b. ¿Se pueden reservar ya? (p. ej. Zagara aún no ha abierto)
        for (Apartamento a : elegidos) {
            if (!config.esReservable(a.getSlug())) {
                throw ApiException.solicitudInvalida(a.getNombre() + " todavía no se puede reservar.");
            }
        }

        // 3. ¿Caben los huéspedes?
        int capacidad = elegidos.stream().mapToInt(Apartamento::getCapacidadMaxima).sum();
        if (pedido.huespedes() > capacidad) {
            throw ApiException.solicitudInvalida(
                    "Máximo " + capacidad + " huéspedes para esta opción; se pidieron " + pedido.huespedes() + ".");
        }

        // 4. ¿Están libres las fechas en todos los apartamentos elegidos?
        //    (ni reservas de la página ni bloqueos que vengan de Airbnb)
        for (Apartamento a : elegidos) {
            boolean ocupado = reservas.existeSolapamiento(
                    a, pedido.checkIn(), pedido.checkOut(), EstadoReserva.CANCELADA)
                    || bloqueos.existeSolapamiento(a, pedido.checkIn(), pedido.checkOut());
            if (ocupado) {
                throw ApiException.conflicto(
                        a.getNombre() + " no está disponible en esas fechas.");
            }
        }

        // 5. Guardar una reserva por apartamento
        List<Reserva> guardadas = elegidos.stream()
                .map(a -> reservas.save(new Reserva(
                        a, pedido.checkIn(), pedido.checkOut(),
                        pedido.nombre().trim(), pedido.apellido().trim(), pedido.email().trim(),
                        limpiar(pedido.telefono()), pedido.huespedes(),
                        limpiar(pedido.pais()), limpiar(pedido.mensaje()))))
                .toList();

        long noches = ChronoUnit.DAYS.between(pedido.checkIn(), pedido.checkOut());
        List<Long> ids = guardadas.stream().map(Reserva::getId).toList();
        List<String> nombres = elegidos.stream().map(Apartamento::getNombre).toList();

        // 6. Avisar a quien le interese (los emails). Se envía de verdad solo si la transacción termina bien.
        Reserva r = guardadas.get(0);
        eventos.publishEvent(new ReservaCreadaEvent(ids, nombres, r.getCheckIn(), r.getCheckOut(), noches,
                r.getHuespedes(), r.getNombre(), r.getApellido(), r.getEmail(), r.getTelefono(),
                r.getPais(), r.getMensaje(), pedido.idiomaNormalizado()));

        return new ReservaCreadaResponse(ids, nombres,
                pedido.checkIn(), pedido.checkOut(), noches, EstadoReserva.PENDIENTE);
    }

    /** Campos opcionales: texto vacío o solo espacios se guarda como null. */
    private static String limpiar(String texto) {
        return (texto == null || texto.isBlank()) ? null : texto.trim();
    }
}
