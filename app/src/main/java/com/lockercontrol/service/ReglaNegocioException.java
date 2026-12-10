package com.lockercontrol.service;

/**
 * Excepcion de dominio para rechazos controlados por reglas RD-01 a RD-07.
 */
public class ReglaNegocioException extends RuntimeException {

    public ReglaNegocioException(String message) {
        super(message);
    }
}
