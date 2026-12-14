package it.fioredamalfi.backend.airbnb;

import java.time.LocalDate;

import it.fioredamalfi.backend.apartamento.Apartamento;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

/**
 * Fechas ocupadas que vienen de otra plataforma (hoy, Airbnb).
 *
 * No son reservas nuestras: no sabemos quién es el huésped, solo que esos días no están libres.
 * Se borran y se vuelven a crear en cada sincronización.
 */
@Entity
public class BloqueoExterno {

    public static final String ORIGEN_AIRBNB = "AIRBNB";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "apartamento_id")
    private Apartamento apartamento;

    @Column(nullable = false)
    private LocalDate inicio;

    /** Día de salida: no incluido, igual que checkOut en Reserva. */
    @Column(nullable = false)
    private LocalDate fin;

    @Column(nullable = false, length = 20)
    private String origen;

    /** Identificador del evento en el calendario de origen. */
    @Column(length = 255)
    private String uid;

    protected BloqueoExterno() {
    }

    public BloqueoExterno(Apartamento apartamento, LocalDate inicio, LocalDate fin, String origen, String uid) {
        this.apartamento = apartamento;
        this.inicio = inicio;
        this.fin = fin;
        this.origen = origen;
        this.uid = uid;
    }

    public Long getId() { return id; }
    public Apartamento getApartamento() { return apartamento; }
    public LocalDate getInicio() { return inicio; }
    public LocalDate getFin() { return fin; }
    public String getOrigen() { return origen; }
    public String getUid() { return uid; }
}
