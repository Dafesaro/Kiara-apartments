package it.fioredamalfi.backend.apartamento;

import java.util.List;

/**
 * Traduce lo que elige el usuario en la página ("Rosa", "Zagara", "Entrambi")
 * a la lista de slugs de apartamentos reales.
 *
 * Clase "final" con constructor privado y solo métodos static: es una clase de utilidades,
 * no tiene sentido crear objetos de ella.
 */
public final class Seleccion {

    /** Valor especial del formulario: Rosa y Zagara juntas. */
    public static final String AMBOS = "entrambi";

    private Seleccion() {
    }

    public static List<String> slugs(String eleccion) {
        String limpio = eleccion.trim().toLowerCase();
        return limpio.equals(AMBOS) ? List.of("rosa", "zagara") : List.of(limpio);
    }
}
