package it.fioredamalfi.backend.apartamento;

import java.util.List;

import org.springframework.stereotype.Service;

/**
 * Lógica de negocio de los apartamentos.
 *
 * @Service registra la clase en Spring para que pueda inyectarla donde se necesite.
 */
@Service
public class ApartamentoService {

    private final ApartamentoRepository repositorio;

    // Inyección de dependencias: Spring nos pasa el repositorio por el constructor.
    // Nunca escribimos "new ApartamentoRepository()".
    public ApartamentoService(ApartamentoRepository repositorio) {
        this.repositorio = repositorio;
    }

    public List<ApartamentoResponse> listar() {
        return repositorio.findAll().stream()
                .map(ApartamentoResponse::desde)
                .toList();
    }
}
