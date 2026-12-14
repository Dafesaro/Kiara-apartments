package it.fioredamalfi.backend.airbnb;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import it.fioredamalfi.backend.apartamento.Apartamento;
import it.fioredamalfi.backend.ical.EventoIcal;

/**
 * Guarda los bloqueos que llegan de un calendario externo.
 *
 * Está en una clase aparte de la descarga a propósito: @Transactional solo funciona cuando
 * el método se llama DESDE OTRA clase (Spring envuelve el objeto con un "proxy" que abre y
 * cierra la transacción; una llamada interna con this.metodo() no pasa por ese proxy).
 */
@Service
public class BloqueoExternoService {

    private final BloqueoExternoRepository bloqueos;

    public BloqueoExternoService(BloqueoExternoRepository bloqueos) {
        this.bloqueos = bloqueos;
    }

    /**
     * Sustituye todos los bloqueos de ese apartamento y origen por los nuevos eventos.
     * Borrar y volver a crear es lo más simple: así también desaparecen las reservas
     * que se cancelaron en Airbnb.
     *
     * @return cuántos bloqueos quedaron guardados
     */
    @Transactional
    public int reemplazar(Apartamento apartamento, String origen, List<EventoIcal> eventos) {
        bloqueos.borrarDe(apartamento, origen);
        List<BloqueoExterno> nuevos = eventos.stream()
                .map(e -> new BloqueoExterno(apartamento, e.inicio(), e.fin(), origen, e.uid()))
                .toList();
        bloqueos.saveAll(nuevos);
        return nuevos.size();
    }
}
