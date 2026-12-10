package com.lockercontrol.controller;

import com.lockercontrol.service.ValidacionUtil;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.util.StringUtils;

/**
 * Formulario de entrada para registro de estudiante con formatos reales de Bolivia.
 */
public class EstudianteForm {

    @NotBlank(message = "El código del estudiante es obligatorio.")
    @Pattern(regexp = ValidacionUtil.REGEX_CODIGO_ESTUDIANTE,
            message = "Ingrese un RU (6–10 dígitos), CI boliviano (ej. 8452310-LP) o código EST- válido.")
    private String codigoEstudiante;

    @NotBlank(message = "El nombre completo es obligatorio.")
    @Pattern(regexp = ValidacionUtil.REGEX_NOMBRE,
            message = "Ingrese nombre y apellido reales (solo letras, mínimo 2 palabras).")
    private String nombreCompleto;

    @Pattern(regexp = ValidacionUtil.REGEX_CORREO,
            message = "Ingrese un correo electrónico real válido (ej. nombre@dominio.edu.bo).")
    @Size(max = 120, message = "El correo no puede superar 120 caracteres.")
    private String correo;

    @Pattern(regexp = ValidacionUtil.REGEX_TELEFONO,
            message = "Ingrese un teléfono de Bolivia válido: celular (6 o 7 + 7 dígitos) o fijo (2/3/4), opcional +591.")
    private String telefono;

    public String getCodigoEstudiante() {
        return codigoEstudiante;
    }

    public void setCodigoEstudiante(String codigoEstudiante) {
        this.codigoEstudiante = codigoEstudiante == null ? null : codigoEstudiante.trim();
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto == null ? null : ValidacionUtil.normalizarEspacios(nombreCompleto);
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = StringUtils.hasText(correo) ? correo.trim() : null;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = StringUtils.hasText(telefono) ? telefono.trim().replaceAll("[\\s-]+", "") : null;
    }
}
