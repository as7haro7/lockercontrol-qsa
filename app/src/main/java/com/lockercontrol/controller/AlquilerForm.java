package com.lockercontrol.controller;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * Formulario de entrada para formalizar un alquiler (CU-03 / RF05).
 */
public class AlquilerForm {

    @NotNull(message = "Debe seleccionar un estudiante.")
    private Long estudianteId;

    @NotNull(message = "Debe seleccionar un casillero.")
    private Long casilleroId;

    @NotNull(message = "La fecha de inicio es obligatoria.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fechaInicio = LocalDate.now();

    @NotNull(message = "La fecha de fin es obligatoria.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fechaFin = LocalDate.now().plusMonths(6);

    @NotNull(message = "El importe pactado en BOB es obligatorio.")
    private BigDecimal importePactado;

    public Long getEstudianteId() {
        return estudianteId;
    }

    public void setEstudianteId(Long estudianteId) {
        this.estudianteId = estudianteId;
    }

    public Long getCasilleroId() {
        return casilleroId;
    }

    public void setCasilleroId(Long casilleroId) {
        this.casilleroId = casilleroId;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDate fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public LocalDate getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(LocalDate fechaFin) {
        this.fechaFin = fechaFin;
    }

    public BigDecimal getImportePactado() {
        return importePactado;
    }

    public void setImportePactado(BigDecimal importePactado) {
        this.importePactado = importePactado;
    }
}
