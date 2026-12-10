package com.lockercontrol.controller;

import com.lockercontrol.service.ValidacionUtil;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * Formulario de entrada para registro de casillero (el estado inicial siempre es DISPONIBLE).
 */
public class CasilleroForm {

    @NotBlank(message = "El código del casillero es obligatorio.")
    @Pattern(regexp = ValidacionUtil.REGEX_CODIGO_CASILLERO,
            message = "Combine letras y números (3 a 20 caracteres, ej. CAS-A01).")
    private String codigo;

    @NotBlank(message = "La ubicación es obligatoria.")
    @Pattern(regexp = ValidacionUtil.REGEX_UBICACION,
            message = "La ubicación debe describir un lugar real (ej. Bloque A - Piso 1).")
    private String ubicacion;

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo == null ? null : codigo.trim();
    }

    public String getUbicacion() {
        return ubicacion;
    }

    public void setUbicacion(String ubicacion) {
        this.ubicacion = ubicacion == null ? null : ValidacionUtil.normalizarEspacios(ubicacion);
    }
}
