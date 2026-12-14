package it.fioredamalfi.backend.apartamento;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

/**
 * Acceso a la tabla de apartamentos.
 *
 * Es solo una interfaz: Spring crea la implementación por nosotros.
 * Al extender JpaRepository ya tenemos findAll(), findById(), save(), deleteById()...
 */
public interface ApartamentoRepository extends JpaRepository<Apartamento, Long> {

    // Spring entiende el nombre del método y genera la consulta:
    // "SELECT * FROM apartamento WHERE slug = ?"
    Optional<Apartamento> findBySlug(String slug);

    /**
     * Igual que buscar por slug, pero "bloquea" esas filas hasta que termine la transacción.
     *
     * Si dos personas reservan el mismo apartamento en el mismo instante, la segunda espera
     * a que la primera termine; así nunca pasan las dos la comprobación de fechas libres.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from Apartamento a where a.slug in :slugs order by a.id")
    List<Apartamento> bloquearPorSlugs(@Param("slugs") List<String> slugs);
}
