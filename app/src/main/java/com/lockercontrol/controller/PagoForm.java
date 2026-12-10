package com.lockercontrol.controller;

import com.lockercontrol.service.ValidacionUtil;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import org.springframework.util.StringUtils;

/**
 * Formulario de entrada para registro de pago en BOB (CU-04 / RF02).
 */
public class PagoForm {

    @NotNull(message = "El monto del pago en BOB es obligatorio.")
    private BigDecimal monto;

    @Size(max = 200, message = "La observación no puede superar 200 caracteres.")
    @Pattern(regexp = ValidacionUtil.REGEX_OBSERVACION,
            message = "La observación contiene caracteres no válidos.")
    private String observacion;

    public BigDecimal getMonto() {
        return monto;
    }

    public void setMonto(BigDecimal monto) {
        this.monto = monto;
    }

    public String getObservacion() {
        return observacion;
    }

    public void setObservacion(String observacion) {
        this.observacion = StringUtils.hasText(observacion) ? ValidacionUtil.normalizarEspacios(observacion) : null;
    }
}
