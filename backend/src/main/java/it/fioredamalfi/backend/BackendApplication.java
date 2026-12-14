package it.fioredamalfi.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Punto de entrada.
 *
 * @EnableScheduling: activa las tareas automáticas (@Scheduled), como la sincronización con Airbnb.
 * @ConfigurationPropertiesScan: busca las clases @ConfigurationProperties (como IcalProperties).
 */
@SpringBootApplication
@EnableScheduling
@ConfigurationPropertiesScan
public class BackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(BackendApplication.class, args);
	}

}
