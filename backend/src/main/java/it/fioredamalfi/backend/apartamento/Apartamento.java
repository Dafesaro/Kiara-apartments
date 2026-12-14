package it.fioredamalfi.backend.apartamento;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/**
 * Un apartamento que se alquila (Rosa, Zagara...).
 *
 * @Entity le dice a Spring/JPA que esta clase es una tabla de la base de datos:
 * cada objeto Apartamento es una fila, y cada atributo es una columna.
 *
 * El enlace iCal de Airbnb NO se guarda aquí: es secreto, así que vive en la configuración
 * (ver IcalProperties).
 */
@Entity
public class Apartamento {

    @Id // clave primaria: identifica cada fila de forma única
    @GeneratedValue(strategy = GenerationType.IDENTITY) // la base de datos asigna el número solo
    private Long id;

    /** Nombre corto para URLs, p. ej. "rosa" → /ical/rosa.ics */
    @Column(nullable = false, unique = true)
    private String slug;

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false)
    private int capacidadMaxima;

    // JPA necesita un constructor vacío para poder crear objetos al leer de la base de datos.
    protected Apartamento() {
    }

    public Apartamento(String slug, String nombre, int capacidadMaxima) {
        this.slug = slug;
        this.nombre = nombre;
        this.capacidadMaxima = capacidadMaxima;
    }

    public Long getId() {
        return id;
    }

    public String getSlug() {
        return slug;
    }

    public String getNombre() {
        return nombre;
    }

    public int getCapacidadMaxima() {
        return capacidadMaxima;
    }
}
