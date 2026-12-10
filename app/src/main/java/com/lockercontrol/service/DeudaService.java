package com.lockercontrol.service;

import com.lockercontrol.model.Alquiler;
import com.lockercontrol.model.Estudiante;
import com.lockercontrol.repository.AlquilerRepository;
import com.lockercontrol.repository.EstudianteRepository;
import com.lockercontrol.repository.PagoRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Servicio de calculo de deuda pendiente (CD-S05 / Modulo McCabe 2 / RF03 / CU-05 / RD-04).
 */
@Service
@Transactional(readOnly = true)
public class DeudaService {

    private final AlquilerRepository alquilerRepository;
    private final PagoRepository pagoRepository;
    private final EstudianteRepository estudianteRepository;

    public DeudaService(
            AlquilerRepository alquilerRepository,
            PagoRepository pagoRepository,
            EstudianteRepository estudianteRepository) {
        this.alquilerRepository = alquilerRepository;
        this.pagoRepository = pagoRepository;
        this.estudianteRepository = estudianteRepository;
    }

    public BigDecimal calcularDeudaAlquiler(Long alquilerId) {
        if (alquilerId == null) {
            throw new ReglaNegocioException("El identificador del alquiler es obligatorio.");
        }
        Alquiler alquiler = alquilerRepository.findById(alquilerId)
                .orElseThrow(() -> new ReglaNegocioException("El alquiler solicitado no existe."));

        BigDecimal importePactado = MonedaUtil.normalizarEscala(alquiler.getImportePactado());
        BigDecimal sumaPagos = MonedaUtil.normalizarEscala(pagoRepository.sumMontoByAlquilerId(alquilerId));
        BigDecimal deuda = importePactado.subtract(sumaPagos);

        if (deuda.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalStateException(
                    "Inconsistencia financiera: los pagos superan el importe pactado del alquiler #" + alquilerId);
        }
        return deuda;
    }

    public BigDecimal calcularDeudaEstudiante(Long estudianteId) {
        if (estudianteId == null) {
            throw new ReglaNegocioException("El identificador del estudiante es obligatorio.");
        }
        if (!estudianteRepository.existsById(estudianteId)) {
            throw new ReglaNegocioException("El estudiante solicitado no existe.");
        }

        List<Alquiler> alquileres = alquilerRepository.findByEstudianteId(estudianteId);
        BigDecimal deudaTotal = new BigDecimal("0.00");
        for (Alquiler alquiler : alquileres) {
            deudaTotal = deudaTotal.add(calcularDeudaAlquiler(alquiler.getId()));
        }
        return deudaTotal;
    }

    public BigDecimal calcularTotalPagadoAlquiler(Long alquilerId) {
        if (alquilerId == null) {
            return new BigDecimal("0.00");
        }
        return MonedaUtil.normalizarEscala(pagoRepository.sumMontoByAlquilerId(alquilerId));
    }

    public List<ResumenDeudaAlquiler> resumirDeudasAlquileres(List<Alquiler> alquileres) {
        return alquileres.stream()
                .map(a -> {
                    BigDecimal pactado = MonedaUtil.normalizarEscala(a.getImportePactado());
                    BigDecimal pagado = calcularTotalPagadoAlquiler(a.getId());
                    BigDecimal deuda = calcularDeudaAlquiler(a.getId());
                    return new ResumenDeudaAlquiler(a, pactado, pagado, deuda);
                })
                .toList();
    }

    public List<ResumenDeudaEstudiante> resumirDeudasEstudiantes(List<Estudiante> estudiantes) {
        return estudiantes.stream()
                .map(e -> {
                    List<Alquiler> alquileres = alquilerRepository.findByEstudianteId(e.getId());
                    BigDecimal deuda = calcularDeudaEstudiante(e.getId());
                    return new ResumenDeudaEstudiante(e, alquileres.size(), deuda);
                })
                .toList();
    }

    public record ResumenDeudaAlquiler(
            Alquiler alquiler,
            BigDecimal importePactado,
            BigDecimal totalPagado,
            BigDecimal deudaPendiente) {

        public int porcentajePagado() {
            if (importePactado == null || importePactado.signum() <= 0 || totalPagado == null) {
                return 0;
            }
            int pct = totalPagado.multiply(BigDecimal.valueOf(100))
                    .divide(importePactado, 0, java.math.RoundingMode.HALF_UP)
                    .intValue();
            return Math.min(100, Math.max(0, pct));
        }
    }

    public record ResumenDeudaEstudiante(
            Estudiante estudiante,
            int cantidadAlquileres,
            BigDecimal deudaTotal) {
    }
}
