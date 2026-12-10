package com.lockercontrol.repository;

import com.lockercontrol.model.Casillero;
import com.lockercontrol.model.EstadoCasillero;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Repositorio JPA de casilleros con bloqueo pesimista para asignacion (CD-R03 / RD-01).
 */
public interface CasilleroRepository extends JpaRepository<Casillero, Long> {

    boolean existsByCodigo(String codigo);

    List<Casillero> findByEstado(EstadoCasillero estado);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM Casillero c WHERE c.id = :id")
    Optional<Casillero> findByIdForUpdate(@Param("id") Long id);
}
