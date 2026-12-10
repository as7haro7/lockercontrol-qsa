package com.lockercontrol.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Pago monetario inmutable en BOB aplicado a un alquiler (CD-E05 / RF02 / RD-06).
 */
@Entity
@Table(name = "pagos")
public class Pago {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "alquiler_id", nullable = false)
    private Alquiler alquiler;

    @Column(name = "monto", nullable = false, precision = 12, scale = 2)
    private BigDecimal monto;

    @Column(name = "fecha_pago", nullable = false)
    private LocalDateTime fechaPago;

    @Column(name = "observacion", length = 200)
    private String observacion;

    public Pago() {
    }

    public Pago(Alquiler alquiler, BigDecimal monto, LocalDateTime fechaPago, String observacion) {
        this.alquiler = alquiler;
        this.monto = monto;
        this.fechaPago = fechaPago;
        this.observacion = observacion;
    }

    public Long getId() {
        return id;
    }

    public Alquiler getAlquiler() {
        return alquiler;
    }

    public LocalDateTime getFechaPago() {
        return fechaPago;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public String getObservacion() {
        return observacion;
    }
}
