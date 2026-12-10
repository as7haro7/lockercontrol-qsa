package com.lockercontrol;

import com.lockercontrol.model.Casillero;
import com.lockercontrol.model.EstadoCasillero;
import com.lockercontrol.model.Estudiante;
import com.lockercontrol.repository.AlquilerRepository;
import com.lockercontrol.repository.CasilleroRepository;
import com.lockercontrol.repository.EstudianteRepository;
import com.lockercontrol.repository.PagoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@WithMockUser(username = "encargado", roles = "ENCARGADO")
class EstudiantesCasillerosIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EstudianteRepository estudianteRepository;

    @Autowired
    private CasilleroRepository casilleroRepository;

    @Autowired
    private AlquilerRepository alquilerRepository;

    @Autowired
    private PagoRepository pagoRepository;

    @BeforeEach
    void cleanDb() {
        pagoRepository.deleteAll();
        alquilerRepository.deleteAll();
        casilleroRepository.deleteAll();
        estudianteRepository.deleteAll();
    }

    @Test
    void cpCn04_registroExitosoDeEstudianteValido() throws Exception {
        mockMvc.perform(post("/estudiantes")
                        .with(csrf())
                        .param("codigoEstudiante", "EST-1001")
                        .param("nombreCompleto", "Ana Pérez")
                        .param("correo", "ana.perez@ejemplo.edu")
                        .param("telefono", "70000001"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/estudiantes"))
                .andExpect(flash().attributeExists("mensajeExito"));

        assertThat(estudianteRepository.existsByCodigoEstudiante("EST-1001")).isTrue();

        mockMvc.perform(get("/estudiantes"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("EST-1001")))
                .andExpect(content().string(containsString("Ana Pérez")));
    }

    @Test
    void cpCn05_rechazoEstudianteDuplicadoYCamposVacios() throws Exception {
        mockMvc.perform(post("/estudiantes")
                        .with(csrf())
                        .param("codigoEstudiante", "EST-1001")
                        .param("nombreCompleto", "Ana Pérez"))
                .andExpect(status().is3xxRedirection());

        long conteoInicial = estudianteRepository.count();

        // Caso A: codigo duplicado
        mockMvc.perform(post("/estudiantes")
                        .with(csrf())
                        .param("codigoEstudiante", "EST-1001")
                        .param("nombreCompleto", "Otro Nombre"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Ya existe un estudiante registrado")));

        // Caso B: nombre vacio
        mockMvc.perform(post("/estudiantes")
                        .with(csrf())
                        .param("codigoEstudiante", "EST-1002")
                        .param("nombreCompleto", ""))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("El nombre completo es obligatorio.")));

        assertThat(estudianteRepository.count()).isEqualTo(conteoInicial);
        assertThat(estudianteRepository.existsByCodigoEstudiante("EST-1002")).isFalse();
    }

    @Test
    void cpCn06_registroExitosoDeCasilleroDisponible() throws Exception {
        mockMvc.perform(post("/casilleros")
                        .with(csrf())
                        .param("codigo", "CAS-A01")
                        .param("ubicacion", "Bloque A - Piso 1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/casilleros"))
                .andExpect(flash().attributeExists("mensajeExito"));

        Casillero casillero = casilleroRepository.findAll().stream()
                .filter(c -> "CAS-A01".equals(c.getCodigo()))
                .findFirst()
                .orElseThrow();
        assertThat(casillero.getEstado()).isEqualTo(EstadoCasillero.DISPONIBLE);
    }

    @Test
    void cpCn07_rechazoCasilleroConCodigoDuplicadoOVacio() throws Exception {
        mockMvc.perform(post("/casilleros")
                        .with(csrf())
                        .param("codigo", "CAS-A01")
                        .param("ubicacion", "Bloque A - Piso 1"))
                .andExpect(status().is3xxRedirection());

        long conteoInicial = casilleroRepository.count();

        mockMvc.perform(post("/casilleros")
                        .with(csrf())
                        .param("codigo", "CAS-A01")
                        .param("ubicacion", "Bloque B"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Ya existe un casillero registrado")));

        mockMvc.perform(post("/casilleros")
                        .with(csrf())
                        .param("codigo", "")
                        .param("ubicacion", "Bloque B"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("El código del casillero es obligatorio.")));

        assertThat(casilleroRepository.count()).isEqualTo(conteoInicial);
    }

    @Test
    void editarEstudianteConservaIdYRechazaCodigoDuplicado() throws Exception {
        var ana = estudianteRepository.save(new Estudiante("EST-1001", "Ana Pérez", null, null));
        estudianteRepository.save(new Estudiante("EST-1002", "Luis Gómez", null, null));

        mockMvc.perform(get("/estudiantes/{id}/editar", ana.getId()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Editar estudiante")));
        mockMvc.perform(post("/estudiantes/{id}/editar", ana.getId()).with(csrf())
                        .param("codigoEstudiante", "EST-1002").param("nombreCompleto", "Ana Rojas"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Ya existe un estudiante registrado")));
        mockMvc.perform(post("/estudiantes/{id}/editar", ana.getId()).with(csrf())
                        .param("codigoEstudiante", "EST-1003").param("nombreCompleto", "Ana Rojas"))
                .andExpect(redirectedUrl("/estudiantes"));

        var actualizado = estudianteRepository.findById(ana.getId()).orElseThrow();
        assertThat(actualizado.getCodigoEstudiante()).isEqualTo("EST-1003");
        assertThat(actualizado.getNombreCompleto()).isEqualTo("Ana Rojas");
        assertThat(estudianteRepository.count()).isEqualTo(2);
    }

    @Test
    void estudianteInactivoNoPuedeRecibirAlquilerYPuedeReactivarse() throws Exception {
        var ana = estudianteRepository.save(new Estudiante("EST-1001", "Ana Pérez", null, null));
        var casillero = casilleroRepository.save(new Casillero("CAS-A01", "Bloque A", EstadoCasillero.DISPONIBLE));

        mockMvc.perform(post("/estudiantes/{id}/estado", ana.getId()).with(csrf()).param("activo", "false"))
                .andExpect(redirectedUrl("/estudiantes"));
        assertThat(estudianteRepository.findById(ana.getId()).orElseThrow().isActivo()).isFalse();
        mockMvc.perform(post("/alquileres").with(csrf())
                        .param("estudianteId", ana.getId().toString()).param("casilleroId", casillero.getId().toString())
                        .param("importePactado", "100.00").param("fechaInicio", "2026-12-01")
                        .param("fechaFin", "2026-12-31"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("El estudiante seleccionado está inactivo")));
        assertThat(alquilerRepository.count()).isZero();
        assertThat(casilleroRepository.findById(casillero.getId()).orElseThrow().getEstado())
                .isEqualTo(EstadoCasillero.DISPONIBLE);

        mockMvc.perform(post("/estudiantes/{id}/estado", ana.getId()).with(csrf()).param("activo", "true"))
                .andExpect(redirectedUrl("/estudiantes"));
        assertThat(estudianteRepository.findById(ana.getId()).orElseThrow().isActivo()).isTrue();
    }

    @Test
    void editarYDesactivarCasilleroConservaIdYProtegeOcupacion() throws Exception {
        var casillero = casilleroRepository.save(new Casillero("CAS-A01", "Bloque A", EstadoCasillero.DISPONIBLE));
        var ocupado = casilleroRepository.save(new Casillero("CAS-A02", "Bloque A", EstadoCasillero.OCUPADO));

        mockMvc.perform(post("/casilleros/{id}/editar", casillero.getId()).with(csrf())
                        .param("codigo", "CAS-A02").param("ubicacion", "Bloque B"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Ya existe un casillero registrado")));
        mockMvc.perform(post("/casilleros/{id}/editar", casillero.getId()).with(csrf())
                        .param("codigo", "CAS-B01").param("ubicacion", "Bloque B"))
                .andExpect(redirectedUrl("/casilleros"));
        mockMvc.perform(post("/casilleros/{id}/estado", casillero.getId()).with(csrf()).param("activo", "false"))
                .andExpect(redirectedUrl("/casilleros"));
        assertThat(casilleroRepository.findById(casillero.getId()).orElseThrow().getCodigo()).isEqualTo("CAS-B01");
        assertThat(casilleroRepository.findById(casillero.getId()).orElseThrow().getEstado())
                .isEqualTo(EstadoCasillero.INACTIVO);
        mockMvc.perform(post("/casilleros/{id}/estado", casillero.getId()).with(csrf()).param("activo", "true"))
                .andExpect(redirectedUrl("/casilleros"));
        assertThat(casilleroRepository.findById(casillero.getId()).orElseThrow().getEstado())
                .isEqualTo(EstadoCasillero.DISPONIBLE);

        mockMvc.perform(post("/casilleros/{id}/estado", ocupado.getId()).with(csrf()).param("activo", "false"))
                .andExpect(redirectedUrl("/casilleros"))
                .andExpect(flash().attributeExists("mensajeError"));
        assertThat(casilleroRepository.findById(ocupado.getId()).orElseThrow().getEstado())
                .isEqualTo(EstadoCasillero.OCUPADO);
    }
}
