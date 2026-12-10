package com.lockercontrol.repository;

import com.lockercontrol.model.Estudiante;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositorio JPA de estudiantes (CD-R02).
 */
public interface EstudianteRepository extends JpaRepository<Estudiante, Long> {

    boolean existsByCodigoEstudiante(String codigoEstudiante);

    List<Estudiante> findByActivoTrueOrderByNombreCompletoAsc();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT e FROM Estudiante e WHERE e.id = :id")
    Optional<Estudiante> findByIdForUpdate(@Param("id") Long id);

    Optional<Estudiante> findByCodigoEstudiante(String codigoEstudiante);
}
