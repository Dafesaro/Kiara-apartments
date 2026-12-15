package it.fioredamalfi.backend.reserva;

import java.time.LocalDate;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Lo que el front envía (en JSON) al pedir una reserva: los campos del formulario de prenota.html.
 *
 * Las anotaciones de validación las comprueba Spring ANTES de llegar a nuestro código
 * (gracias a @Valid en el controlador). Si algo falla, responde 400 con la lista de errores.
 *
 * apartamento: "rosa", "zagara" o "entrambi" (los dos juntos).
 * idioma: "it" o "en" (opcional; por defecto italiano). Decide el idioma del email al cliente.
 */
public record ReservaRequest(
        @NotBlank String apartamento,
        @NotNull @FutureOrPresent LocalDate checkIn,
        @NotNull LocalDate checkOut,
        @NotBlank @Size(max = 100) String nombre,
        @NotBlank @Size(max = 100) String apellido,
        @NotBlank @Email @Size(max = 200) String email,
        @Size(max = 40) String telefono,
        @Min(1) @Max(9) int huespedes,
        @Size(max = 100) String pais,
        @Size(max = 2000) String mensaje,
        @AssertTrue(message = "debe aceptar la política de privacidad") boolean privacidad,
        @Size(max = 5) String idioma) {

    /** Constructor sin idioma (italiano). Un record puede tener constructores extra que llamen al principal. */
    public ReservaRequest(String apartamento, LocalDate checkIn, LocalDate checkOut, String nombre,
                          String apellido, String email, String telefono, int huespedes, String pais,
                          String mensaje, boolean privacidad) {
        this(apartamento, checkIn, checkOut, nombre, apellido, email, telefono, huespedes, pais,
                mensaje, privacidad, null);
    }

    /** "en" si el cliente usaba la web en inglés; "it" en cualquier otro caso. */
    public String idiomaNormalizado() {
        return "en".equalsIgnoreCase(idioma == null ? "" : idioma.trim()) ? "en" : "it";
    }
}
