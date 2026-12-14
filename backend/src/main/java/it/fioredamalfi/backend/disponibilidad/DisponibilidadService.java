package it.fioredamalfi.backend.disponibilidad;

import java.time.LocalDate;
import java.util.List;
import java.util.SortedSet;
import java.util.TreeSet;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import it.fioredamalfi.backend.airbnb.BloqueoExterno;
import it.fioredamalfi.backend.airbnb.BloqueoExternoRepository;
import it.fioredamalfi.backend.apartamento.ApartamentoRepository;
import it.fioredamalfi.backend.apartamento.Seleccion;
import it.fioredamalfi.backend.error.ApiException;
import it.fioredamalfi.backend.reserva.EstadoReserva;
import it.fioredamalfi.backend.reserva.Reserva;
import it.fioredamalfi.backend.reserva.ReservaRepository;

/**
 * Calcula qué noches están ocupadas: reservas de la página + bloqueos que vienen de Airbnb.
 * El front no distingue el origen; solo ve "ocupado".
 */
@Service
public class DisponibilidadService {

    /** Límite para que nadie pida, por ejemplo, 100 años de calendario de golpe. */
    private static final int MAX_DIAS = 2 * 366;

    private final ReservaRepository reservas;
    private final BloqueoExternoRepository bloqueos;
    private final ApartamentoRepository apartamentos;

    public DisponibilidadService(ReservaRepository reservas, BloqueoExternoRepository bloqueos,
                                 ApartamentoRepository apartamentos) {
        this.reservas = reservas;
        this.bloqueos = bloqueos;
        this.apartamentos = apartamentos;
    }

    @Transactional(readOnly = true) // solo lee: la BD puede optimizarlo
    public DisponibilidadResponse consultar(String eleccion, LocalDate desde, LocalDate hasta) {
        if (!hasta.isAfter(desde)) {
            throw ApiException.solicitudInvalida("'hasta' debe ser posterior a 'desde'.");
        }
        if (desde.plusDays(MAX_DIAS).isBefore(hasta)) {
            throw ApiException.solicitudInvalida("El rango máximo es de " + MAX_DIAS + " días.");
        }

        List<String> slugs = Seleccion.slugs(eleccion);
        for (String slug : slugs) {
            if (apartamentos.findBySlug(slug).isEmpty()) {
                throw ApiException.noEncontrado("No existe el apartamento '" + eleccion + "'.");
            }
        }

        // TreeSet: no repite fechas y las mantiene ordenadas
        SortedSet<LocalDate> noches = new TreeSet<>();
        for (Reserva r : reservas.buscarActivasEnRango(slugs, desde, hasta, EstadoReserva.CANCELADA)) {
            agregarNoches(noches, r.getCheckIn(), r.getCheckOut(), desde, hasta);
        }
        for (BloqueoExterno b : bloqueos.buscarEnRango(slugs, desde, hasta)) {
            agregarNoches(noches, b.getInicio(), b.getFin(), desde, hasta);
        }
        return new DisponibilidadResponse(eleccion.trim().toLowerCase(), desde, hasta, List.copyOf(noches));
    }

    /** Añade cada noche desde la llegada hasta la víspera de la salida, recortando al rango pedido. */
    private static void agregarNoches(SortedSet<LocalDate> noches, LocalDate llegada, LocalDate salida,
                                      LocalDate desde, LocalDate hasta) {
        for (LocalDate d = llegada; d.isBefore(salida); d = d.plusDays(1)) {
            if (!d.isBefore(desde) && d.isBefore(hasta)) {
                noches.add(d);
            }
        }
    }
}
