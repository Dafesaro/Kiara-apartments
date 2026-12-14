package it.fioredamalfi.backend.apartamento;

/**
 * Lo que el front recibe en JSON cuando pide un apartamento.
 *
 * No devolvemos la entidad directamente: así decidimos exactamente qué ve el front,
 * y si la entidad cambia, el JSON no cambia sin querer. Esto se llama DTO (Data Transfer Object).
 *
 * "record" es una clase corta de Java 16+: crea constructor, getters, equals y toString solo.
 *
 * @param reservable si hoy se puede reservar (si no, la web lo muestra como "Prossimamente")
 */
public record ApartamentoResponse(String slug, String nombre, int capacidadMaxima, boolean reservable) {

    public static ApartamentoResponse desde(Apartamento a, boolean reservable) {
        return new ApartamentoResponse(a.getSlug(), a.getNombre(), a.getCapacidadMaxima(), reservable);
    }
}
