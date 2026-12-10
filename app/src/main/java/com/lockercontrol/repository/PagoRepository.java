package com.lockercontrol.repository;

import com.lockercontrol.model.Pago;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Repositorio JPA de pagos inmutables (CD-R05 / RD-06).
 */
public interface PagoRepository extends JpaRepository<Pago, Long> {

    List<Pago> findByAlquilerIdOrderByFechaPagoAsc(Long alquilerId);

    @Query("SELECT COALESCE(SUM(p.monto), 0) FROM Pago p WHERE p.alquiler.id = :alquilerId")
    BigDecimal sumMontoByAlquilerId(@Param("alquilerId") Long alquilerId);
}
