package it.fioredamalfi.backend.correo;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import it.fioredamalfi.backend.reserva.ReservaCreadaEvent;

class PlantillasCorreoTest {

    private static ReservaCreadaEvent reserva(String nombre, String mensaje, String idioma) {
        return new ReservaCreadaEvent(List.of(7L), List.of("Rosa"),
                LocalDate.of(2027, 1, 18), LocalDate.of(2027, 1, 21), 3, 2,
                nombre, "Rossi", "giulia@example.com", "+39 333 1234567", "Italia", mensaje, idioma);
    }

    @Test
    void elAvisoAlDuenoLlevaTodosLosDatosYSeRespondeAlCliente() {
        Correo c = PlantillasCorreo.avisoAlDueno(reserva("Giulia", "Arriviamo tardi", "it"), "dueno@ejemplo.it");

        assertThat(c.para()).isEqualTo("dueno@ejemplo.it");
        assertThat(c.responderA()).isEqualTo("giulia@example.com");
        assertThat(c.asunto()).contains("Rosa", "18 gennaio 2027", "Giulia Rossi");
        assertThat(c.html()).contains("+39 333 1234567", "Arriviamo tardi", "[7]", "21 gennaio 2027");
    }

    @Test
    void laConfirmacionSaleEnElIdiomaDelCliente() {
        Correo it = PlantillasCorreo.confirmacionAlCliente(reserva("Giulia", null, "it"), "dueno@ejemplo.it");
        Correo en = PlantillasCorreo.confirmacionAlCliente(reserva("John", null, "en"), "dueno@ejemplo.it");

        assertThat(it.para()).isEqualTo("giulia@example.com");
        assertThat(it.responderA()).isEqualTo("dueno@ejemplo.it");
        assertThat(it.asunto()).contains("Abbiamo ricevuto");
        assertThat(it.html()).contains("Grazie, Giulia", "18 gennaio 2027", "acconto del 30%");
        assertThat(en.asunto()).contains("We received");
        assertThat(en.html()).contains("Thank you, John", "18 January 2027", "30% deposit");
    }

    @Test
    void elTextoDelClienteNoPuedeMeterHtml() {
        Correo c = PlantillasCorreo.avisoAlDueno(
                reserva("<script>alert(1)</script>", "<b>hola</b>", "it"), "dueno@ejemplo.it");

        assertThat(c.html()).doesNotContain("<script>", "<b>hola</b>");
        assertThat(c.html()).contains("&lt;script&gt;", "&lt;b&gt;hola&lt;/b&gt;");
    }

    @Test
    void elAsuntoNoAceptaSaltosDeLinea() {
        Correo c = PlantillasCorreo.avisoAlDueno(reserva("Giulia\r\nBcc: spam@x.com", null, "it"), "d@e.it");

        assertThat(c.asunto()).doesNotContain("\r", "\n").contains("Giulia Bcc: spam@x.com");
    }

    @Test
    void elModoArchivoGuardaUnHtmlPorEmail(@TempDir Path carpeta) throws Exception {
        // @TempDir: JUnit crea una carpeta temporal y la borra al terminar
        ArchivoEnvioCorreo envio = new ArchivoEnvioCorreo(carpeta, "web@ejemplo.it");

        envio.enviar(new Correo("cliente@ejemplo.it", "dueno@ejemplo.it", "Prueba", "<p>Hola</p>"));

        try (var archivos = Files.list(carpeta)) {
            List<Path> lista = archivos.toList();
            assertThat(lista).hasSize(1);
            assertThat(lista.get(0).getFileName().toString()).endsWith("_cliente_ejemplo.it.html");
            assertThat(Files.readString(lista.get(0)))
                    .contains("CORREO DE PRUEBA", "web@ejemplo.it", "dueno@ejemplo.it", "<p>Hola</p>");
        }
    }
}
