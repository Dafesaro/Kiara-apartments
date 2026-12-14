package it.fioredamalfi.backend.apartamento;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Puerta de entrada HTTP para los apartamentos.
 *
 * @RestController: lo que devuelven los métodos se convierte en JSON automáticamente.
 * @RequestMapping: todas las rutas de esta clase empiezan por /api/apartamentos.
 */
@RestController
@RequestMapping("/api/apartamentos")
public class ApartamentoController {

    private final ApartamentoService servicio;

    public ApartamentoController(ApartamentoService servicio) {
        this.servicio = servicio;
    }

    /** GET /api/apartamentos → lista de apartamentos */
    @GetMapping
    public List<ApartamentoResponse> listar() {
        return servicio.listar();
    }
}
