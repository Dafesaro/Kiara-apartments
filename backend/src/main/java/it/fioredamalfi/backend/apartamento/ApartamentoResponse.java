package it.fioredamalfi.backend.apartamento;

/**
 * Lo que el front recibe en JSON cuando pide un apartamento.
 *
 * No devolvemos la entidad directamente: así decidimos exactamente qué ve el front,
 * y si la entidad cambia, el JSON no cambia sin querer. Esto se llama DTO (Data Transfer Object).
 *
 * "record" es una clase corta de Java 16+: crea constructor, getters, equals y toString solo.
 */
public record ApartamentoResponse(String slug, String nombre, int capacidadMaxima) {

    public static ApartamentoResponse desde(Apartamento a) {
        return new ApartamentoResponse(a.getSlug(), a.getNombre(), a.getCapacidadMaxima());
    }
}
