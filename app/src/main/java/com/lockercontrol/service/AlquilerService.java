package com.lockercontrol.service;

import com.lockercontrol.model.Alquiler;
import com.lockercontrol.model.Casillero;
import com.lockercontrol.model.EstadoAlquiler;
import com.lockercontrol.model.EstadoCasillero;
import com.lockercontrol.model.Estudiante;
import com.lockercontrol.repository.AlquilerRepository;
import com.lockercontrol.repository.CasilleroRepository;
import com.lockercontrol.repository.EstudianteRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Logica de negocio para asignacion de casilleros y alquileres (CD-S03 / RF05 / CU-03 / RD-01).
 */
@Service
public class AlquilerService {

    private final AlquilerRepository alquilerRepository;
    private final EstudianteRepository estudianteRepository;
    private final CasilleroRepository casilleroRepository;

    public AlquilerService(
            AlquilerRepository alquilerRepository,
            EstudianteRepository estudianteRepository,
            CasilleroRepository casilleroRepository) {
        this.alquilerRepository = alquilerRepository;
        this.estudianteRepository = estudianteRepository;
        this.casilleroRepository = casilleroRepository;
    }

    @Transactional
    public Alquiler asignarCasillero(
            Long estudianteId,
            Long casilleroId,
            BigDecimal importe,
            LocalDate inicio,
            LocalDate fin) {
        if (estudianteId == null) {
            throw new ReglaNegocioException("Debe seleccionar un estudiante.");
        }
        if (casilleroId == null) {
            throw new ReglaNegocioException("Debe seleccionar un casillero.");
        }
        ValidacionUtil.validarRangoFechasAlquiler(inicio, fin);

        BigDecimal importeNormalizado = MonedaUtil.validarImportePositivo(importe, "importe pactado");

        Estudiante estudiante = estudianteRepository.findByIdForUpdate(estudianteId)
                .orElseThrow(() -> new ReglaNegocioException("El estudiante seleccionado no existe."));

        if (!estudiante.isActivo()) {
            throw new ReglaNegocioException("El estudiante seleccionado está inactivo.");
        }

        Casillero casillero = casilleroRepository.findByIdForUpdate(casilleroId)
                .orElseThrow(() -> new ReglaNegocioException("El casillero seleccionado no existe."));

        if (casillero.getEstado() != EstadoCasillero.DISPONIBLE) {
            throw new ReglaNegocioException(
                    "El casillero '" + casillero.getCodigo() + "' no está disponible para alquiler.");
        }
        if (alquilerRepository.existsByCasilleroIdAndEstado(casilleroId, EstadoAlquiler.ACTIVO)) {
            throw new ReglaNegocioException(
                    "El casillero '" + casillero.getCodigo() + "' ya tiene un alquiler activo.");
        }

        casillero.setEstado(EstadoCasillero.OCUPADO);
        casilleroRepository.save(casillero);

        Alquiler alquiler = new Alquiler(
                estudiante,
                casillero,
                inicio,
                fin,
                importeNormalizado,
                EstadoAlquiler.ACTIVO
        );
        return alquilerRepository.save(alquiler);
    }

    @Transactional
    public boolean finalizar(Long id) {
        Alquiler alquiler = alquilerRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ReglaNegocioException("El alquiler solicitado no existe."));
        if (alquiler.getEstado() == EstadoAlquiler.FINALIZADO) {
            return false;
        }
        Casillero casillero = casilleroRepository.findByIdForUpdate(alquiler.getCasillero().getId())
                .orElseThrow(() -> new ReglaNegocioException("El casillero del alquiler no existe."));
        alquiler.setEstado(EstadoAlquiler.FINALIZADO);
        casillero.setEstado(EstadoCasillero.DISPONIBLE);
        return true;
    }

    @Transactional(readOnly = true)
    public List<Alquiler> listarAlquileres() {
        List<Alquiler> lista = alquilerRepository.findAll(Sort.by(Sort.Direction.DESC, "id"));
        // Inicializar relaciones lazy para la vista MVC con open-in-view=false
        for (Alquiler a : lista) {
            a.getEstudiante().getNombreCompleto();
            a.getCasillero().getCodigo();
        }
        return lista;
    }

    @Transactional(readOnly = true)
    public Alquiler buscarPorId(Long id) {
        if (id == null) {
            throw new ReglaNegocioException("Debe especificar un alquiler válido.");
        }
        Alquiler alquiler = alquilerRepository.findById(id)
                .orElseThrow(() -> new ReglaNegocioException("El alquiler solicitado no existe."));
        alquiler.getEstudiante().getNombreCompleto();
        alquiler.getCasillero().getCodigo();
        return alquiler;
    }
}
