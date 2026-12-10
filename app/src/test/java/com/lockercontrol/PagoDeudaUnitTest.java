package com.lockercontrol;

import com.lockercontrol.model.Alquiler;
import com.lockercontrol.model.Casillero;
import com.lockercontrol.model.EstadoAlquiler;
import com.lockercontrol.model.EstadoCasillero;
import com.lockercontrol.model.Estudiante;
import com.lockercontrol.model.Pago;
import com.lockercontrol.repository.AlquilerRepository;
import com.lockercontrol.repository.EstudianteRepository;
import com.lockercontrol.repository.PagoRepository;
import com.lockercontrol.service.DeudaService;
import com.lockercontrol.service.MonedaUtil;
import com.lockercontrol.service.PagoService;
import com.lockercontrol.service.ReglaNegocioException;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Pruebas unitarias de caja blanca y limites por camino independiente para PagoService (CB-001) y DeudaService (CB-002).
 */
@ExtendWith(MockitoExtension.class)
class PagoDeudaUnitTest {

    @Mock
    private AlquilerRepository alquilerRepository;

    @Mock
    private PagoRepository pagoRepository;

    @Mock
    private EstudianteRepository estudianteRepository;

    private DeudaService deudaService;
    private PagoService pagoService;

    @BeforeEach
    void setUp() {
        deudaService = new DeudaService(alquilerRepository, pagoRepository, estudianteRepository);
        pagoService = new PagoService(pagoRepository, alquilerRepository, deudaService);
    }

    // --- CB-001: PagoService.registrarPago (V(G) = 5 -> 5 caminos independientes + validaciones delegadas) ---

    @Test
    @DisplayName("CB-001 Camino 1 (1-2-3-13): alquilerId nulo rechaza sin consultar repositorio")
    void cb01_camino1_alquilerIdNulo() {
        assertThatThrownBy(() -> pagoService.registrarPago(null, new BigDecimal("10.00"), "Cuota 1"))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("alquiler válido");
        verify(pagoRepository, never()).save(any());
    }

    @Test
    @DisplayName("D05: un alquiler finalizado conserva su deuda cobrable")
    void alquilerFinalizadoAdmiteAbonos() throws Exception {
        Alquiler finalizado = crearAlquiler(2L, new BigDecimal("100.00"), EstadoAlquiler.FINALIZADO);
        when(alquilerRepository.findByIdForUpdate(2L)).thenReturn(Optional.of(finalizado));
        when(alquilerRepository.findById(2L)).thenReturn(Optional.of(finalizado));
        when(pagoRepository.sumMontoByAlquilerId(2L)).thenReturn(new BigDecimal("40.00"));
        when(pagoRepository.save(any(Pago.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        Pago pago = pagoService.registrarPago(2L, new BigDecimal("10.00"), null);

        assertThat(pago.getAlquiler()).isSameAs(finalizado);
        assertThat(pago.getMonto()).isEqualByComparingTo("10.00");
    }

    @Test
    @DisplayName("CB-001 Camino 3 (1-2-4-5-7-8-9-13): alquiler saldado (deuda 0.00 BOB) rechaza pago")
    void cb01_camino3_alquilerYaSaldado() throws Exception {
        Alquiler saldado = crearAlquiler(3L, new BigDecimal("50.00"), EstadoAlquiler.ACTIVO);
        when(alquilerRepository.findByIdForUpdate(3L)).thenReturn(Optional.of(saldado));
        when(alquilerRepository.findById(3L)).thenReturn(Optional.of(saldado));
        when(pagoRepository.sumMontoByAlquilerId(3L)).thenReturn(new BigDecimal("50.00"));

        assertThatThrownBy(() -> pagoService.registrarPago(3L, new BigDecimal("0.01"), null))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("saldado");
        verify(pagoRepository, never()).save(any());
    }

    @Test
    @DisplayName("CB-001 Camino 4 (1-2-4-5-7-8-10-11-13): sobrepago supera deuda pendiente")
    void cb01_camino4_sobrepago() throws Exception {
        Alquiler activo = crearAlquiler(4L, new BigDecimal("50.00"), EstadoAlquiler.ACTIVO);
        when(alquilerRepository.findByIdForUpdate(4L)).thenReturn(Optional.of(activo));
        when(alquilerRepository.findById(4L)).thenReturn(Optional.of(activo));
        when(pagoRepository.sumMontoByAlquilerId(4L)).thenReturn(BigDecimal.ZERO);

        assertThatThrownBy(() -> pagoService.registrarPago(4L, new BigDecimal("50.01"), "Sobrepago"))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("supera la deuda");
        verify(pagoRepository, never()).save(any());
    }

    @Test
    @DisplayName("CB-001 Camino 5 (1-2-4-5-7-8-10-12-13): pago válido persiste monto y normaliza observación")
    void cb01_camino5_pagoValido() throws Exception {
        Alquiler activo = crearAlquiler(4L, new BigDecimal("50.00"), EstadoAlquiler.ACTIVO);
        when(alquilerRepository.findByIdForUpdate(4L)).thenReturn(Optional.of(activo));
        when(alquilerRepository.findById(4L)).thenReturn(Optional.of(activo));
        when(pagoRepository.sumMontoByAlquilerId(4L)).thenReturn(new BigDecimal("10.00"));
        when(pagoRepository.save(any(Pago.class))).thenAnswer(inv -> inv.getArgument(0));

        Pago pagoValido = pagoService.registrarPago(4L, new BigDecimal("20.00"), "  Cuota 1  ");
        assertThat(pagoValido.getMonto()).isEqualByComparingTo("20.00");
        assertThat(pagoValido.getObservacion()).isEqualTo("Cuota 1");

        Pago pagoSinObs = pagoService.registrarPago(4L, new BigDecimal("5.00"), "   ");
        assertThat(pagoSinObs.getObservacion()).isNull();
    }

    @Test
    @DisplayName("CB-001 Delegadas: importe inválido, alquiler inexistente, observación inválida y listado")
    void cb01_validacionesDelegadas() throws Exception {
        assertThatThrownBy(() -> pagoService.registrarPago(1L, null, null))
                .isInstanceOf(ReglaNegocioException.class);
        assertThatThrownBy(() -> pagoService.registrarPago(1L, new BigDecimal("10.005"), null))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("fracciones de centavo");
        assertThatThrownBy(() -> pagoService.registrarPago(1L, MonedaUtil.MAX_IMPORTE.add(new BigDecimal("0.01")), null))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("límite máximo");

        when(alquilerRepository.findByIdForUpdate(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> pagoService.registrarPago(99L, new BigDecimal("10.00"), null))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("no existe");

        Alquiler activo = crearAlquiler(4L, new BigDecimal("50.00"), EstadoAlquiler.ACTIVO);
        when(alquilerRepository.findByIdForUpdate(4L)).thenReturn(Optional.of(activo));
        when(alquilerRepository.findById(4L)).thenReturn(Optional.of(activo));
        when(pagoRepository.sumMontoByAlquilerId(4L)).thenReturn(BigDecimal.ZERO);

        assertThatThrownBy(() -> pagoService.registrarPago(4L, new BigDecimal("10.00"), "x".repeat(201)))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("200 caracteres");
        assertThatThrownBy(() -> pagoService.registrarPago(4L, new BigDecimal("10.00"), "@@@"))
                .isInstanceOf(ReglaNegocioException.class);
        assertThat(pagoService.listarPagosDeAlquiler(null)).isEmpty();
    }

    // --- CB-002A: DeudaService.calcularDeudaAlquiler (V(G) = 3 -> 3 caminos independientes) ---

    @Test
    @DisplayName("CB-002A Camino 1 (1-2-3-8): alquilerId nulo rechaza cálculo")
    void cb02a_camino1_alquilerIdNulo() {
        assertThatThrownBy(() -> deudaService.calcularDeudaAlquiler(null))
                .isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    @DisplayName("CB-002A Camino 2 (1-2-4-5-6-8): suma de pagos superior al pactado lanza inconsistencia financiera")
    void cb02a_camino2_inconsistenciaNegativa() throws Exception {
        Alquiler alquiler = crearAlquiler(1L, new BigDecimal("100.00"), EstadoAlquiler.ACTIVO);
        when(alquilerRepository.findById(1L)).thenReturn(Optional.of(alquiler));
        when(pagoRepository.sumMontoByAlquilerId(1L)).thenReturn(new BigDecimal("100.01"));

        assertThatThrownBy(() -> deudaService.calcularDeudaAlquiler(1L))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Inconsistencia financiera");
    }

    @Test
    @DisplayName("CB-002A Camino 3 (1-2-4-5-7-8): deuda exacta igual a pactado menos pagos y caso inexistente")
    void cb02a_camino3_calculoValidoYDelegada() throws Exception {
        Alquiler alquiler = crearAlquiler(1L, new BigDecimal("100.00"), EstadoAlquiler.ACTIVO);
        when(alquilerRepository.findById(1L)).thenReturn(Optional.of(alquiler));
        when(pagoRepository.sumMontoByAlquilerId(1L)).thenReturn(new BigDecimal("40.00"));
        assertThat(deudaService.calcularDeudaAlquiler(1L)).isEqualByComparingTo("60.00");

        when(alquilerRepository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> deudaService.calcularDeudaAlquiler(99L))
                .isInstanceOf(ReglaNegocioException.class);
        assertThat(deudaService.calcularTotalPagadoAlquiler(null)).isEqualByComparingTo("0.00");
    }

    // --- CB-002B: DeudaService.calcularDeudaEstudiante (V(G) = 4 -> 4 caminos independientes) ---

    @Test
    @DisplayName("CB-002B Camino 1 (1-2-3-10): estudianteId nulo rechaza consulta")
    void cb02b_camino1_estudianteIdNulo() {
        assertThatThrownBy(() -> deudaService.calcularDeudaEstudiante(null))
                .isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    @DisplayName("CB-002B Camino 2 (1-2-4-5-10): estudiante inexistente rechaza consulta")
    void cb02b_camino2_estudianteInexistente() {
        when(estudianteRepository.existsById(99L)).thenReturn(false);
        assertThatThrownBy(() -> deudaService.calcularDeudaEstudiante(99L))
                .isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    @DisplayName("CB-002B Camino 3 (1-2-4-6-7-9-10): estudiante sin alquileres (0 iteraciones) retorna 0.00 BOB")
    void cb02b_camino3_sinAlquileres() {
        when(estudianteRepository.existsById(1L)).thenReturn(true);
        when(alquilerRepository.findByEstudianteId(1L)).thenReturn(List.of());
        assertThat(deudaService.calcularDeudaEstudiante(1L)).isEqualByComparingTo("0.00");
    }

    @Test
    @DisplayName("CB-002B Camino 4 (1-2-4-6-7-8-7-9-10): suma deuda exacta de múltiples alquileres")
    void cb02b_camino4_multiplesAlquileres() throws Exception {
        Alquiler a1 = crearAlquiler(10L, new BigDecimal("100.00"), EstadoAlquiler.ACTIVO);
        Alquiler a2 = crearAlquiler(11L, new BigDecimal("50.00"), EstadoAlquiler.ACTIVO);
        when(estudianteRepository.existsById(2L)).thenReturn(true);
        when(alquilerRepository.findByEstudianteId(2L)).thenReturn(List.of(a1, a2));
        when(alquilerRepository.findById(10L)).thenReturn(Optional.of(a1));
        when(alquilerRepository.findById(11L)).thenReturn(Optional.of(a2));
        when(pagoRepository.sumMontoByAlquilerId(10L)).thenReturn(new BigDecimal("25.50"));
        when(pagoRepository.sumMontoByAlquilerId(11L)).thenReturn(new BigDecimal("50.00"));

        assertThat(deudaService.calcularDeudaEstudiante(2L)).isEqualByComparingTo("74.50");

        DeudaService.ResumenDeudaAlquiler rCero = new DeudaService.ResumenDeudaAlquiler(a1, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO);
        DeudaService.ResumenDeudaAlquiler rTope = new DeudaService.ResumenDeudaAlquiler(a1, new BigDecimal("50.00"), new BigDecimal("60.00"), BigDecimal.ZERO);
        assertThat(rCero.porcentajePagado()).isZero();
        assertThat(rTope.porcentajePagado()).isEqualTo(100);
    }

    private Alquiler crearAlquiler(Long id, BigDecimal importe, EstadoAlquiler estado) throws Exception {
        Estudiante est = new Estudiante("EST-1", "Ana Pérez", null, null);
        Casillero cas = new Casillero("CAS-1", "Bloque A", EstadoCasillero.OCUPADO);
        Alquiler alquiler = new Alquiler(
                est,
                cas,
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 6, 30),
                importe,
                estado
        );
        Field idField = Alquiler.class.getDeclaredField("id");
        idField.setAccessible(true);
        idField.set(alquiler, id);
        return alquiler;
    }
}
