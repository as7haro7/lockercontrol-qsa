package com.lockercontrol.service;

import com.lockercontrol.model.Casillero;
import com.lockercontrol.model.EstadoCasillero;
import com.lockercontrol.repository.CasilleroRepository;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Logica de negocio para el inventario de casilleros (CD-S02 / RF04 / CU-02 / RD-07).
 */
@Service
public class CasilleroService {

    private final CasilleroRepository casilleroRepository;

    public CasilleroService(CasilleroRepository casilleroRepository) {
        this.casilleroRepository = casilleroRepository;
    }

    @Transactional
    public Casillero registrarCasillero(Casillero casillero) {
        casillero.setEstado(EstadoCasillero.DISPONIBLE);
        aplicarDatos(casillero, casillero);
        return casilleroRepository.save(casillero);
    }

    @Transactional
    public Casillero editar(Long id, Casillero datos) {
        Casillero casillero = bloquear(id);
        aplicarDatos(casillero, datos);
        return casillero;
    }

    private void aplicarDatos(Casillero casillero, Casillero datos) {
        String codigo = ValidacionUtil.validarCodigoCasillero(datos.getCodigo());
        String ubicacion = ValidacionUtil.validarUbicacion(datos.getUbicacion());

        boolean codigoNuevo = casillero.getId() == null || !codigo.equals(casillero.getCodigo());
        if (codigoNuevo && casilleroRepository.existsByCodigo(codigo)) {
            throw new ReglaNegocioException("Ya existe un casillero registrado con el código '" + codigo + "'.");
        }

        casillero.setCodigo(codigo);
        casillero.setUbicacion(ubicacion);
    }

    @Transactional(readOnly = true)
    public List<Casillero> listarCasilleros() {
        return casilleroRepository.findAll(Sort.by(Sort.Direction.ASC, "codigo"));
    }

    @Transactional(readOnly = true)
    public List<Casillero> listarDisponibles() {
        return casilleroRepository.findByEstado(EstadoCasillero.DISPONIBLE);
    }

    @Transactional
    public void cambiarEstado(Long id, boolean activo) {
        Casillero casillero = bloquear(id);
        if (casillero.getEstado() == EstadoCasillero.OCUPADO) {
            throw new ReglaNegocioException("El casillero está ocupado. Finaliza el alquiler para liberarlo.");
        }
        casillero.setEstado(activo ? EstadoCasillero.DISPONIBLE : EstadoCasillero.INACTIVO);
    }

    @Transactional(readOnly = true)
    public Casillero buscarPorId(Long id) {
        return casilleroRepository.findById(id)
                .orElseThrow(() -> new ReglaNegocioException("El casillero solicitado no existe."));
    }

    private Casillero bloquear(Long id) {
        return casilleroRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ReglaNegocioException("El casillero solicitado no existe."));
    }
}
