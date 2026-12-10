package com.lockercontrol.service;

import com.lockercontrol.model.Estudiante;
import com.lockercontrol.repository.EstudianteRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * Logica de negocio para el padron de estudiantes (CD-S01 / RF01 / CU-01 / RD-07).
 */
@Service
public class EstudianteService {

    private final EstudianteRepository estudianteRepository;

    public EstudianteService(EstudianteRepository estudianteRepository) {
        this.estudianteRepository = estudianteRepository;
    }

    @Transactional
    public Estudiante registrarEstudiante(Estudiante estudiante) {
        aplicarDatos(estudiante, estudiante);
        return estudianteRepository.save(estudiante);
    }

    @Transactional
    public Estudiante editar(Long id, Estudiante datos) {
        Estudiante estudiante = bloquear(id);
        aplicarDatos(estudiante, datos);
        return estudiante;
    }

    private void aplicarDatos(Estudiante estudiante, Estudiante datos) {
        String codigo = ValidacionUtil.validarCodigoEstudiante(datos.getCodigoEstudiante());
        String nombre = ValidacionUtil.validarNombre(datos.getNombreCompleto(), "nombre completo");
        String correo = ValidacionUtil.validarCorreoOpcional(datos.getCorreo());
        String telefono = ValidacionUtil.validarTelefonoOpcional(datos.getTelefono());

        boolean codigoNuevo = estudiante.getId() == null || !codigo.equals(estudiante.getCodigoEstudiante());
        if (codigoNuevo && estudianteRepository.existsByCodigoEstudiante(codigo)) {
            throw new ReglaNegocioException("Ya existe un estudiante registrado con el código '" + codigo + "'.");
        }

        estudiante.setCodigoEstudiante(codigo);
        estudiante.setNombreCompleto(nombre);
        estudiante.setCorreo(correo);
        estudiante.setTelefono(telefono);
    }

    @Transactional(readOnly = true)
    public List<Estudiante> listarEstudiantes() {
        return estudianteRepository.findAll(Sort.by(Sort.Direction.ASC, "nombreCompleto"));
    }

    @Transactional(readOnly = true)
    public Estudiante buscarPorId(Long id) {
        if (id == null) {
            throw new ReglaNegocioException("Debe seleccionar un estudiante válido.");
        }
        return estudianteRepository.findById(id)
                .orElseThrow(() -> new ReglaNegocioException("El estudiante solicitado no existe."));
    }

    @Transactional(readOnly = true)
    public Optional<Estudiante> buscarPorCodigo(String codigoEstudiante) {
        if (!StringUtils.hasText(codigoEstudiante)) {
            return Optional.empty();
        }
        return estudianteRepository.findByCodigoEstudiante(codigoEstudiante.trim());
    }

    @Transactional
    public void cambiarEstado(Long id, boolean activo) {
        bloquear(id).setActivo(activo);
    }

    @Transactional(readOnly = true)
    public List<Estudiante> listarActivos() {
        return estudianteRepository.findByActivoTrueOrderByNombreCompletoAsc();
    }

    private Estudiante bloquear(Long id) {
        return estudianteRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ReglaNegocioException("El estudiante solicitado no existe."));
    }
}
