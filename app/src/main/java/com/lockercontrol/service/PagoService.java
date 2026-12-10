package com.lockercontrol.service;

import com.lockercontrol.model.Alquiler;
import com.lockercontrol.model.Pago;
import com.lockercontrol.repository.AlquilerRepository;
import com.lockercontrol.repository.PagoRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Servicio de registro de pagos inmutables (CD-S04 / Modulo McCabe 1 / RF02 / CU-04 / RD-03 / RD-06).
 */
@Service
public class PagoService {

    private final PagoRepository pagoRepository;
    private final AlquilerRepository alquilerRepository;
    private final DeudaService deudaService;

    public PagoService(
            PagoRepository pagoRepository,
            AlquilerRepository alquilerRepository,
            DeudaService deudaService) {
        this.pagoRepository = pagoRepository;
        this.alquilerRepository = alquilerRepository;
        this.deudaService = deudaService;
    }

    @Transactional
    public Pago registrarPago(Long alquilerId, BigDecimal monto, String observacion) {
        if (alquilerId == null) {
            throw new ReglaNegocioException("Debe seleccionar un alquiler válido.");
        }

        BigDecimal montoNormalizado = MonedaUtil.validarImportePositivo(monto, "monto del pago");

        Alquiler alquiler = alquilerRepository.findByIdForUpdate(alquilerId)
                .orElseThrow(() -> new ReglaNegocioException("El alquiler seleccionado no existe."));

        BigDecimal deudaActual = deudaService.calcularDeudaAlquiler(alquiler.getId());
        if (deudaActual.compareTo(BigDecimal.ZERO) == 0) {
            throw new ReglaNegocioException("El alquiler ya está completamente saldado (0.00 BOB).");
        }
        if (montoNormalizado.compareTo(deudaActual) > 0) {
            throw new ReglaNegocioException(
                    "El monto (" + montoNormalizado + " BOB) supera la deuda pendiente (" + deudaActual + " BOB).");
        }

        String observacionLimpia = ValidacionUtil.validarObservacionOpcional(observacion);

        Pago pago = new Pago(alquiler, montoNormalizado, LocalDateTime.now(), observacionLimpia);
        return pagoRepository.save(pago);
    }

    @Transactional(readOnly = true)
    public List<Pago> listarPagosDeAlquiler(Long alquilerId) {
        if (alquilerId == null) {
            return List.of();
        }
        return pagoRepository.findByAlquilerIdOrderByFechaPagoAsc(alquilerId);
    }
}
