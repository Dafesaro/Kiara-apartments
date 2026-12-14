package it.fioredamalfi.backend.reserva;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/reservas")
public class ReservaController {

    private final ReservaService servicio;

    public ReservaController(ReservaService servicio) {
        this.servicio = servicio;
    }

    /**
     * POST /api/reservas → crea una solicitud de reserva.
     *
     * @RequestBody: convierte el JSON recibido en un ReservaRequest.
     * @Valid: comprueba las anotaciones de ReservaRequest (@NotBlank, @Email...).
     * @ResponseStatus(CREATED): si todo va bien responde 201 "Created" en vez de 200.
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReservaCreadaResponse crear(@Valid @RequestBody ReservaRequest pedido) {
        return servicio.crear(pedido);
    }
}
