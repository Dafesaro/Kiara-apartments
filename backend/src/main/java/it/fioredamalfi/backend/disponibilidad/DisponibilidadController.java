package it.fioredamalfi.backend.disponibilidad;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DisponibilidadController {

    private final DisponibilidadService servicio;

    public DisponibilidadController(DisponibilidadService servicio) {
        this.servicio = servicio;
    }

    /**
     * GET /api/apartamentos/rosa/disponibilidad?desde=2027-01-01&hasta=2027-03-01
     *
     * @PathVariable: toma "rosa" de la URL.
     * @RequestParam: toma desde/hasta de después del "?". Son opcionales:
     * si faltan, se usa desde hoy hasta dentro de 18 meses.
     */
    @GetMapping("/api/apartamentos/{apartamento}/disponibilidad")
    public DisponibilidadResponse consultar(
            @PathVariable String apartamento,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        LocalDate inicio = (desde != null) ? desde : LocalDate.now();
        LocalDate fin = (hasta != null) ? hasta : inicio.plusMonths(18);
        return servicio.consultar(apartamento, inicio, fin);
    }
}
