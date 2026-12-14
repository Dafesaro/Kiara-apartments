package it.fioredamalfi.backend.reserva;

import java.time.Instant;
import java.time.LocalDate;

import it.fioredamalfi.backend.apartamento.Apartamento;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

/**
 * Una solicitud de reserva hecha desde la página.
 *
 * Fechas: checkIn es la noche de llegada; checkOut es el día de salida (esa noche queda libre).
 * Por eso una reserva del 10 al 12 ocupa las noches 10 y 11, y otra puede empezar el 12.
 */
@Entity
public class Reserva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Relación: muchas reservas pertenecen a un apartamento.
    // En la tabla se guarda solo la columna apartamento_id.
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "apartamento_id")
    private Apartamento apartamento;

    @Column(nullable = false)
    private LocalDate checkIn;

    @Column(nullable = false)
    private LocalDate checkOut;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(nullable = false, length = 100)
    private String apellido;

    @Column(nullable = false, length = 200)
    private String email;

    @Column(length = 40)
    private String telefono;

    @Column(nullable = false)
    private int huespedes;

    @Column(length = 100)
    private String pais;

    @Column(length = 2000)
    private String mensaje;

    @Enumerated(EnumType.STRING) // guarda "PENDIENTE" como texto, no como número
    @Column(nullable = false, length = 20)
    private EstadoReserva estado;

    @Column(nullable = false)
    private Instant creadaEn;

    protected Reserva() {
    }

    public Reserva(Apartamento apartamento, LocalDate checkIn, LocalDate checkOut,
                   String nombre, String apellido, String email, String telefono,
                   int huespedes, String pais, String mensaje) {
        this.apartamento = apartamento;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.nombre = nombre;
        this.apellido = apellido;
        this.email = email;
        this.telefono = telefono;
        this.huespedes = huespedes;
        this.pais = pais;
        this.mensaje = mensaje;
        this.estado = EstadoReserva.PENDIENTE; // toda reserva nueva empieza pendiente
        this.creadaEn = Instant.now();
    }

    public Long getId() { return id; }
    public Apartamento getApartamento() { return apartamento; }
    public LocalDate getCheckIn() { return checkIn; }
    public LocalDate getCheckOut() { return checkOut; }
    public String getNombre() { return nombre; }
    public String getApellido() { return apellido; }
    public String getEmail() { return email; }
    public String getTelefono() { return telefono; }
    public int getHuespedes() { return huespedes; }
    public String getPais() { return pais; }
    public String getMensaje() { return mensaje; }
    public EstadoReserva getEstado() { return estado; }
    public Instant getCreadaEn() { return creadaEn; }
}
