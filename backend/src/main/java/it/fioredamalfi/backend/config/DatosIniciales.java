package it.fioredamalfi.backend.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import it.fioredamalfi.backend.apartamento.Apartamento;
import it.fioredamalfi.backend.apartamento.ApartamentoRepository;

/**
 * Carga los apartamentos al arrancar si la base de datos está vacía.
 *
 * CommandLineRunner: Spring ejecuta run() una vez, cuando la aplicación termina de arrancar.
 * Datos sacados de appartamenti.html: Rosa hasta 3 huéspedes, Zagara hasta 6.
 */
@Component
public class DatosIniciales implements CommandLineRunner {

    private final ApartamentoRepository apartamentos;

    public DatosIniciales(ApartamentoRepository apartamentos) {
        this.apartamentos = apartamentos;
    }

    @Override
    public void run(String... args) {
        if (apartamentos.count() > 0) {
            return; // ya hay datos, no duplicamos
        }
        apartamentos.save(new Apartamento("rosa", "Rosa", 3));
        apartamentos.save(new Apartamento("zagara", "Zagara", 6));
    }
}
