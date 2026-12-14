package it.fioredamalfi.backend.reserva;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import it.fioredamalfi.backend.apartamento.Apartamento;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    /**
     * ¿Hay alguna reserva no cancelada de este apartamento que se cruce con las fechas pedidas?
     *
     * Dos estancias se solapan cuando una empieza antes de que la otra termine, y viceversa:
     *   existente.checkIn < pedido.checkOut  Y  existente.checkOut > pedido.checkIn
     * Así, salir el día 12 y entrar otro huésped el día 12 NO se considera solapamiento.
     *
     * @Query escribe la consulta en JPQL: parecido a SQL, pero usa nombres de clases y atributos.
     */
    @Query("""
            select count(r) > 0 from Reserva r
            where r.apartamento = :apartamento
              and r.estado <> :cancelada
              and r.checkIn < :checkOut
              and r.checkOut > :checkIn
            """)
    boolean existeSolapamiento(@Param("apartamento") Apartamento apartamento,
                               @Param("checkIn") LocalDate checkIn,
                               @Param("checkOut") LocalDate checkOut,
                               @Param("cancelada") EstadoReserva cancelada);

    /** Reservas no canceladas de esos apartamentos que tocan el rango [desde, hasta). */
    @Query("""
            select r from Reserva r
            where r.apartamento.slug in :slugs
              and r.estado <> :cancelada
              and r.checkIn < :hasta
              and r.checkOut > :desde
            """)
    List<Reserva> buscarActivasEnRango(@Param("slugs") List<String> slugs,
                                       @Param("desde") LocalDate desde,
                                       @Param("hasta") LocalDate hasta,
                                       @Param("cancelada") EstadoReserva cancelada);
}
