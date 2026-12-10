package com.lockercontrol;

import com.lockercontrol.model.Alquiler;
import com.lockercontrol.model.Casillero;
import com.lockercontrol.model.EstadoAlquiler;
import com.lockercontrol.model.EstadoCasillero;
import com.lockercontrol.model.Estudiante;
import com.lockercontrol.repository.AlquilerRepository;
import com.lockercontrol.repository.CasilleroRepository;
import com.lockercontrol.repository.EstudianteRepository;
import com.lockercontrol.repository.PagoRepository;
import com.lockercontrol.service.AlquilerService;
import com.lockercontrol.service.ReglaNegocioException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@WithMockUser(username = "encargado", roles = "ENCARGADO")
class AlquilerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AlquilerService alquilerService;

    @Autowired
    private EstudianteRepository estudianteRepository;

    @Autowired
    private CasilleroRepository casilleroRepository;

    @Autowired
    private AlquilerRepository alquilerRepository;

    @Autowired
    private PagoRepository pagoRepository;

    private Estudiante estudiante1;
    private Estudiante estudiante2;
    private Casillero casillero1;
    private Casillero casillero2;

    @Test
    void finalizarLiberaCasilleroYConservaDeudaCobrableSinLiberarloDosVeces() throws Exception {
        LocalDate inicio = LocalDate.of(2026, 12, 1);
        LocalDate fin = LocalDate.of(2026, 12, 31);
        Alquiler original = alquilerService.asignarCasillero(
                estudiante1.getId(), casillero1.getId(), new BigDecimal("100.00"), inicio, fin);

        mockMvc.perform(post("/alquileres/{id}/finalizar", original.getId()).with(csrf()))
                .andExpect(redirectedUrl("/alquileres/" + original.getId() + "/pagos"));
        assertThat(alquilerRepository.findById(original.getId()).orElseThrow().getEstado())
                .isEqualTo(EstadoAlquiler.FINALIZADO);
        assertThat(casilleroRepository.findById(casillero1.getId()).orElseThrow().getEstado())
                .isEqualTo(EstadoCasillero.DISPONIBLE);
        mockMvc.perform(get("/")).andExpect(content().string(containsString("100.00 BOB")));

        Alquiler nuevo = alquilerService.asignarCasillero(
                estudiante2.getId(), casillero1.getId(), new BigDecimal("50.00"), inicio, fin);
        mockMvc.perform(post("/alquileres/{id}/finalizar", original.getId()).with(csrf()))
                .andExpect(redirectedUrl("/alquileres/" + original.getId() + "/pagos"));
        assertThat(casilleroRepository.findById(casillero1.getId()).orElseThrow().getEstado())
                .isEqualTo(EstadoCasillero.OCUPADO);

        mockMvc.perform(post("/alquileres/{id}/pagos", original.getId()).with(csrf()).param("monto", "100.00"))
                .andExpect(redirectedUrl("/alquileres/" + original.getId() + "/pagos"));
        assertThat(pagoRepository.sumMontoByAlquilerId(original.getId())).isEqualByComparingTo("100.00");
        assertThat(pagoRepository.sumMontoByAlquilerId(nuevo.getId())).isEqualByComparingTo("0.00");
        assertThat(alquilerRepository.findById(nuevo.getId()).orElseThrow().getEstado()).isEqualTo(EstadoAlquiler.ACTIVO);
    }

    @BeforeEach
    void setUp() {
        pagoRepository.deleteAll();
        alquilerRepository.deleteAll();
        casilleroRepository.deleteAll();
        estudianteRepository.deleteAll();

        estudiante1 = estudianteRepository.save(new Estudiante("EST-1001", "Ana Pérez", null, null));
        estudiante2 = estudianteRepository.save(new Estudiante("EST-1002", "Luis Gómez", null, null));
        casillero1 = casilleroRepository.save(new Casillero("CAS-A01", "Bloque A", EstadoCasillero.DISPONIBLE));
        casillero2 = casilleroRepository.save(new Casillero("CAS-A02", "Bloque B", EstadoCasillero.DISPONIBLE));
    }

    @Test
    void cpCn08_asignacionExitosaDeCasilleroDisponible() throws Exception {
        mockMvc.perform(post("/alquileres")
                        .with(csrf())
                        .param("estudianteId", estudiante1.getId().toString())
                        .param("casilleroId", casillero1.getId().toString())
                        .param("fechaInicio", "2026-03-01")
                        .param("fechaFin", "2026-07-31")
                        .param("importePactado", "100.00"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/alquileres"))
                .andExpect(flash().attributeExists("mensajeExito"));

        Casillero actualizado = casilleroRepository.findById(casillero1.getId()).orElseThrow();
        assertThat(actualizado.getEstado()).isEqualTo(EstadoCasillero.OCUPADO);

        List<Alquiler> alquileres = alquilerRepository.findAll();
        assertThat(alquileres).hasSize(1);
        assertThat(alquileres.get(0).getEstado()).isEqualTo(EstadoAlquiler.ACTIVO);
        assertThat(alquileres.get(0).getImportePactado()).isEqualByComparingTo("100.00");
    }

    @Test
    void cpCn09_rechazoCasilleroOcupadoImporteInvalidoYFraccionCentavo() throws Exception {
        // Ocupamos casillero1 primero
        alquilerService.asignarCasillero(
                estudiante1.getId(),
                casillero1.getId(),
                new BigDecimal("100.00"),
                LocalDate.of(2026, 3, 1),
                LocalDate.of(2026, 7, 31)
        );
        long totalPrevio = alquilerRepository.count();

        // Caso A: asignar casillero ocupado
        mockMvc.perform(post("/alquileres")
                        .with(csrf())
                        .param("estudianteId", estudiante2.getId().toString())
                        .param("casilleroId", casillero1.getId().toString())
                        .param("fechaInicio", "2026-03-01")
                        .param("fechaFin", "2026-07-31")
                        .param("importePactado", "50.00"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("no está disponible")));

        // Caso B: importe <= 0.00
        mockMvc.perform(post("/alquileres")
                        .with(csrf())
                        .param("estudianteId", estudiante2.getId().toString())
                        .param("casilleroId", casillero2.getId().toString())
                        .param("fechaInicio", "2026-03-01")
                        .param("fechaFin", "2026-07-31")
                        .param("importePactado", "0.00"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("mayor a 0.00 BOB")));

        // Caso C: fraccion de centavo (D02)
        mockMvc.perform(post("/alquileres")
                        .with(csrf())
                        .param("estudianteId", estudiante2.getId().toString())
                        .param("casilleroId", casillero2.getId().toString())
                        .param("fechaInicio", "2026-03-01")
                        .param("fechaFin", "2026-07-31")
                        .param("importePactado", "50.005"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("fracciones de centavo")));

        // Caso D: fechaFin < fechaInicio
        mockMvc.perform(post("/alquileres")
                        .with(csrf())
                        .param("estudianteId", estudiante2.getId().toString())
                        .param("casilleroId", casillero2.getId().toString())
                        .param("fechaInicio", "2026-07-31")
                        .param("fechaFin", "2026-03-01")
                        .param("importePactado", "50.00"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("anterior a la fecha de inicio")));

        assertThat(alquilerRepository.count()).isEqualTo(totalPrevio);
        assertThat(casilleroRepository.findById(casillero2.getId()).orElseThrow().getEstado())
                .isEqualTo(EstadoCasillero.DISPONIBLE);
    }

    @Test
    void concurrencia_dosTransaccionesRealesSobreMismoCasilleroSoloPermitenUnaAsignacion() throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch listo = new CountDownLatch(2);
        CountDownLatch iniciar = new CountDownLatch(1);

        Callable<Boolean> tarea1 = () -> {
            listo.countDown();
            iniciar.await();
            try {
                alquilerService.asignarCasillero(
                        estudiante1.getId(),
                        casillero2.getId(),
                        new BigDecimal("80.00"),
                        LocalDate.of(2026, 3, 1),
                        LocalDate.of(2026, 7, 31)
                );
                return true;
            } catch (ReglaNegocioException ex) {
                return false;
            }
        };

        Callable<Boolean> tarea2 = () -> {
            listo.countDown();
            iniciar.await();
            try {
                alquilerService.asignarCasillero(
                        estudiante2.getId(),
                        casillero2.getId(),
                        new BigDecimal("80.00"),
                        LocalDate.of(2026, 3, 1),
                        LocalDate.of(2026, 7, 31)
                );
                return true;
            } catch (ReglaNegocioException ex) {
                return false;
            }
        };

        Future<Boolean> f1 = pool.submit(tarea1);
        Future<Boolean> f2 = pool.submit(tarea2);
        listo.await();
        iniciar.countDown();

        List<Boolean> resultados = new ArrayList<>();
        resultados.add(f1.get());
        resultados.add(f2.get());
        pool.shutdown();

        long exitos = resultados.stream().filter(Boolean::booleanValue).count();
        long rechazos = resultados.stream().filter(b -> !b).count();

        assertThat(exitos).isEqualTo(1);
        assertThat(rechazos).isEqualTo(1);
        assertThat(alquilerRepository.findAll()).hasSize(1);
        assertThat(casilleroRepository.findById(casillero2.getId()).orElseThrow().getEstado())
                .isEqualTo(EstadoCasillero.OCUPADO);
    }
}
