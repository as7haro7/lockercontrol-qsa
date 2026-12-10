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
import com.lockercontrol.service.DeudaService;
import com.lockercontrol.service.PagoService;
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
class PagoDeudaIntegrationTest {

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

    @Autowired
    private AlquilerService alquilerService;

    @Autowired
    private PagoService pagoService;

    @Autowired
    private DeudaService deudaService;

    @BeforeEach
    void cleanDb() {
        pagoRepository.deleteAll();
        alquilerRepository.deleteAll();
        casilleroRepository.deleteAll();
        estudianteRepository.deleteAll();
    }

    @Test
    void cpCn10Y11_pagosMinimoParcialYTotalExacto() throws Exception {
        Estudiante est = estudianteRepository.save(new Estudiante("EST-1001", "Ana Pérez", null, null));
        Casillero cas = casilleroRepository.save(new Casillero("CAS-A01", "Bloque A", EstadoCasillero.DISPONIBLE));
        Alquiler alq = alquilerService.asignarCasillero(
                est.getId(), cas.getId(), new BigDecimal("100.00"),
                LocalDate.of(2026, 3, 1), LocalDate.of(2026, 7, 31));

        // CP-CN-10: Pago 1 = 0.01 BOB, Pago 2 = 39.99 BOB -> deuda = 60.00 BOB
        mockMvc.perform(post("/alquileres/" + alq.getId() + "/pagos")
                        .with(csrf())
                        .param("monto", "0.01")
                        .param("observacion", "Pago minimo"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/alquileres/" + alq.getId() + "/pagos"))
                .andExpect(flash().attributeExists("mensajeExito"));

        mockMvc.perform(post("/alquileres/" + alq.getId() + "/pagos")
                        .with(csrf())
                        .param("monto", "39.99")
                        .param("observacion", "Pago parcial"))
                .andExpect(status().is3xxRedirection());

        assertThat(deudaService.calcularDeudaAlquiler(alq.getId())).isEqualByComparingTo("60.00");

        // CP-CN-11: Pago total exacto = 60.00 BOB -> deuda = 0.00 BOB (D05: sin liberacion automatica)
        mockMvc.perform(post("/alquileres/" + alq.getId() + "/pagos")
                        .with(csrf())
                        .param("monto", "60.00")
                        .param("observacion", "Cancelacion total"))
                .andExpect(status().is3xxRedirection());

        assertThat(deudaService.calcularDeudaAlquiler(alq.getId())).isEqualByComparingTo("0.00");
        assertThat(alquilerRepository.findById(alq.getId()).orElseThrow().getEstado())
                .isEqualTo(EstadoAlquiler.ACTIVO);
        assertThat(casilleroRepository.findById(cas.getId()).orElseThrow().getEstado())
                .isEqualTo(EstadoCasillero.OCUPADO);
    }

    @Test
    void cpCn12Y13_rechazoPagoCeroNegativoSobrepagoYFraccionCentavo() throws Exception {
        Estudiante est = estudianteRepository.save(new Estudiante("EST-2001", "Luis Gómez", null, null));
        Casillero cas = casilleroRepository.save(new Casillero("CAS-B01", "Bloque B", EstadoCasillero.DISPONIBLE));
        Alquiler alq = alquilerService.asignarCasillero(
                est.getId(), cas.getId(), new BigDecimal("50.00"),
                LocalDate.of(2026, 3, 1), LocalDate.of(2026, 7, 31));

        // CP-CN-12 Caso A: 0.00
        mockMvc.perform(post("/alquileres/" + alq.getId() + "/pagos")
                        .with(csrf())
                        .param("monto", "0.00"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("mayor a 0.00 BOB")));

        // CP-CN-12 Caso B: -0.01
        mockMvc.perform(post("/alquileres/" + alq.getId() + "/pagos")
                        .with(csrf())
                        .param("monto", "-0.01"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("mayor a 0.00 BOB")));

        // CP-CN-13: Sobrepago 50.01
        mockMvc.perform(post("/alquileres/" + alq.getId() + "/pagos")
                        .with(csrf())
                        .param("monto", "50.01"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("supera la deuda pendiente")));

        // D02: Fraccion de centavo 10.005
        mockMvc.perform(post("/alquileres/" + alq.getId() + "/pagos")
                        .with(csrf())
                        .param("monto", "10.005"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("fracciones de centavo")));

        assertThat(pagoRepository.findByAlquilerIdOrderByFechaPagoAsc(alq.getId())).isEmpty();
        assertThat(deudaService.calcularDeudaAlquiler(alq.getId())).isEqualByComparingTo("50.00");
    }

    @Test
    void cpCn14_consultaDeudaConPagosParcialesSaldadoSinAlquileresYNoEncontrado() throws Exception {
        Estudiante estA = estudianteRepository.save(new Estudiante("EST-A", "Estudiante A", null, null));
        Estudiante estB = estudianteRepository.save(new Estudiante("EST-B", "Estudiante B", null, null));
        Estudiante estC = estudianteRepository.save(new Estudiante("EST-C", "Estudiante C", null, null));

        Casillero casA = casilleroRepository.save(new Casillero("CAS-A", "Bloque A", EstadoCasillero.DISPONIBLE));
        Casillero casB = casilleroRepository.save(new Casillero("CAS-B", "Bloque B", EstadoCasillero.DISPONIBLE));

        Alquiler alqA = alquilerService.asignarCasillero(
                estA.getId(), casA.getId(), new BigDecimal("100.00"),
                LocalDate.of(2026, 3, 1), LocalDate.of(2026, 7, 31));
        pagoService.registrarPago(alqA.getId(), new BigDecimal("25.50"), "Abono 1");
        pagoService.registrarPago(alqA.getId(), new BigDecimal("14.50"), "Abono 2");

        Alquiler alqB = alquilerService.asignarCasillero(
                estB.getId(), casB.getId(), new BigDecimal("80.00"),
                LocalDate.of(2026, 3, 1), LocalDate.of(2026, 7, 31));
        pagoService.registrarPago(alqB.getId(), new BigDecimal("80.00"), "Pago total");

        assertThat(deudaService.calcularDeudaEstudiante(estA.getId())).isEqualByComparingTo("60.00");
        assertThat(deudaService.calcularDeudaEstudiante(estB.getId())).isEqualByComparingTo("0.00");
        assertThat(deudaService.calcularDeudaEstudiante(estC.getId())).isEqualByComparingTo("0.00");

        mockMvc.perform(get("/deudas").param("codigo", "EST-A"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("60.00")));

        mockMvc.perform(get("/deudas").param("codigo", "EST-B"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("0.00")));

        mockMvc.perform(get("/deudas").param("codigo", "EST-C"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("0.00")));

        mockMvc.perform(get("/deudas").param("codigo", "NO-EXISTE"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("No se encontró ningún estudiante")));
    }

    @Test
    void concurrencia_dosPagosSimultaneosImpidenSobrepago() throws Exception {
        Estudiante est = estudianteRepository.save(new Estudiante("EST-CONC", "Estudiante Conc", null, null));
        Casillero cas = casilleroRepository.save(new Casillero("CAS-CONC", "Bloque C", EstadoCasillero.DISPONIBLE));
        Alquiler alq = alquilerService.asignarCasillero(
                est.getId(), cas.getId(), new BigDecimal("100.00"),
                LocalDate.of(2026, 3, 1), LocalDate.of(2026, 7, 31));

        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch listos = new CountDownLatch(2);
        CountDownLatch iniciar = new CountDownLatch(1);

        Callable<Boolean> intento = () -> {
            listos.countDown();
            iniciar.await();
            try {
                pagoService.registrarPago(alq.getId(), new BigDecimal("60.00"), "Pago concurrente");
                return true;
            } catch (ReglaNegocioException ex) {
                return false;
            }
        };

        Future<Boolean> f1 = pool.submit(intento);
        Future<Boolean> f2 = pool.submit(intento);
        listos.await();
        iniciar.countDown();

        List<Boolean> resultados = new ArrayList<>();
        resultados.add(f1.get());
        resultados.add(f2.get());
        pool.shutdown();

        assertThat(resultados.stream().filter(Boolean::booleanValue).count()).isEqualTo(1);
        assertThat(resultados.stream().filter(b -> !b).count()).isEqualTo(1);
        assertThat(deudaService.calcularDeudaAlquiler(alq.getId())).isEqualByComparingTo("40.00");
        assertThat(pagoRepository.findByAlquilerIdOrderByFechaPagoAsc(alq.getId())).hasSize(1);
    }
}
