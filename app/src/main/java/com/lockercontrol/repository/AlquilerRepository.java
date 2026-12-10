package com.lockercontrol.repository;

import com.lockercontrol.model.Alquiler;
import com.lockercontrol.model.EstadoAlquiler;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Repositorio JPA de alquileres con bloqueo pesimista para registro de pagos (CD-R04 / RNF01).
 */
public interface AlquilerRepository extends JpaRepository<Alquiler, Long> {

    boolean existsByCasilleroIdAndEstado(Long casilleroId, EstadoAlquiler estado);

    List<Alquiler> findByEstudianteId(Long estudianteId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM Alquiler a WHERE a.id = :id")
    Optional<Alquiler> findByIdForUpdate(@Param("id") Long id);
}
