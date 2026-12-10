package com.lockercontrol.service;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Validacion monetaria exacta en BOB (RD-02 / D02: escala 2 sin redondeo silencioso).
 */
public final class MonedaUtil {

    public static final BigDecimal MAX_IMPORTE = new BigDecimal("9999999999.99");

    private MonedaUtil() {
    }

    public static BigDecimal validarImportePositivo(BigDecimal monto, String nombreCampo) {
        if (monto == null) {
            throw new ReglaNegocioException("El " + nombreCampo + " es obligatorio.");
        }
        final BigDecimal normalizado;
        try {
            normalizado = monto.setScale(2, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException ex) {
            throw new ReglaNegocioException(
                    "El " + nombreCampo + " no puede tener fracciones de centavo (máximo 2 decimales).");
        }
        if (normalizado.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ReglaNegocioException("El " + nombreCampo + " debe ser mayor a 0.00 BOB.");
        }
        if (normalizado.compareTo(MAX_IMPORTE) > 0) {
            throw new ReglaNegocioException(
                    "El " + nombreCampo + " supera el límite máximo permitido (9999999999.99 BOB).");
        }
        return normalizado;
    }

    public static BigDecimal normalizarEscala(BigDecimal valor) {
        if (valor == null) {
            return new BigDecimal("0.00");
        }
        try {
            return valor.setScale(2, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException ex) {
            throw new ReglaNegocioException("Valor monetario con escala incompatible en base de datos.");
        }
    }
}
