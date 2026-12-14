package it.fioredamalfi.backend.apartamento;

import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * Qué apartamentos se pueden reservar ahora mismo.
 *
 *   fiore.apartamentos.reservables=rosa          ← hoy
 *   fiore.apartamentos.reservables=rosa,zagara   ← cuando abra Zagara
 *
 * Los demás siguen existiendo (salen en la web como "Prossimamente"), pero no aceptan reservas.
 */
@ConfigurationProperties(prefix = "fiore.apartamentos")
public record ApartamentosProperties(@DefaultValue List<String> reservables) {

    public boolean esReservable(String slug) {
        return reservables.stream().anyMatch(r -> r.trim().equalsIgnoreCase(slug));
    }
}
