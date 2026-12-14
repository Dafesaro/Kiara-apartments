package it.fioredamalfi.backend.airbnb;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import it.fioredamalfi.backend.apartamento.Apartamento;

public interface BloqueoExternoRepository extends JpaRepository<BloqueoExterno, Long> {

    /** Misma regla de solapamiento que en las reservas. */
    @Query("""
            select count(b) > 0 from BloqueoExterno b
            where b.apartamento = :apartamento
              and b.inicio < :checkOut
              and b.fin > :checkIn
            """)
    boolean existeSolapamiento(@Param("apartamento") Apartamento apartamento,
                               @Param("checkIn") LocalDate checkIn,
                               @Param("checkOut") LocalDate checkOut);

    @Query("""
            select b from BloqueoExterno b
            where b.apartamento.slug in :slugs
              and b.inicio < :hasta
              and b.fin > :desde
            """)
    List<BloqueoExterno> buscarEnRango(@Param("slugs") List<String> slugs,
                                       @Param("desde") LocalDate desde,
                                       @Param("hasta") LocalDate hasta);

    List<BloqueoExterno> findByApartamentoAndOrigen(Apartamento apartamento, String origen);

    /** @Modifying: esta consulta cambia datos (DELETE), no solo lee. */
    @Modifying
    @Query("delete from BloqueoExterno b where b.apartamento = :apartamento and b.origen = :origen")
    void borrarDe(@Param("apartamento") Apartamento apartamento, @Param("origen") String origen);
}
