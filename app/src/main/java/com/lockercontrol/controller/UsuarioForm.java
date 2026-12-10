package com.lockercontrol.controller;

import com.lockercontrol.service.ValidacionUtil;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * Formulario de entrada para registro de usuario autorizado (previene mass assignment de hash/estado).
 */
public class UsuarioForm {

    @NotBlank(message = "El nombre de usuario es obligatorio.")
    @Pattern(regexp = ValidacionUtil.REGEX_USERNAME,
            message = "Use 3 a 60 caracteres alfanuméricos, punto o guiones (sin espacios).")
    private String username;

    @NotBlank(message = "El nombre completo es obligatorio.")
    @Pattern(regexp = ValidacionUtil.REGEX_NOMBRE,
            message = "Ingrese nombre y apellido reales (solo letras, mínimo 2 palabras).")
    private String nombreCompleto;

    @NotBlank(message = "El rol es obligatorio.")
    @Pattern(regexp = "^(ENCARGADO|ADMIN)$", message = "Seleccione un rol válido.")
    private String rol = "ENCARGADO";

    @NotBlank(message = "La contraseña inicial es obligatoria.")
    @Pattern(regexp = ValidacionUtil.REGEX_PASSWORD_SEGURA,
            message = "La contraseña debe tener 6 a 100 caracteres e incluir letras y números.")
    private String password;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username == null ? null : username.trim();
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto == null ? null : ValidacionUtil.normalizarEspacios(nombreCompleto);
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol == null ? null : rol.trim();
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
