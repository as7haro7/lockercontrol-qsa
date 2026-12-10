package com.lockercontrol.controller;

import com.lockercontrol.model.Alquiler;
import com.lockercontrol.model.EstadoAlquiler;
import com.lockercontrol.model.EstadoCasillero;
import com.lockercontrol.repository.CasilleroRepository;
import com.lockercontrol.repository.EstudianteRepository;
import com.lockercontrol.service.AlquilerService;
import com.lockercontrol.service.DeudaService;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Controlador de autenticacion y panel operativo con KPIs y graficas reales (CD-W01 / CU-06).
 */
@Controller
public class AuthController {

    private final EstudianteRepository estudianteRepository;
    private final CasilleroRepository casilleroRepository;
    private final AlquilerService alquilerService;
    private final DeudaService deudaService;

    public AuthController(
            EstudianteRepository estudianteRepository,
            CasilleroRepository casilleroRepository,
            AlquilerService alquilerService,
            DeudaService deudaService) {
        this.estudianteRepository = estudianteRepository;
        this.casilleroRepository = casilleroRepository;
        this.alquilerService = alquilerService;
        this.deudaService = deudaService;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/")
    public String index(Model model) {
        long totalEstudiantes = estudianteRepository.count();
        long totalCasilleros = casilleroRepository.count();
        long casillerosDisponibles = casilleroRepository.findByEstado(EstadoCasillero.DISPONIBLE).size();
        long casillerosOcupados = casilleroRepository.findByEstado(EstadoCasillero.OCUPADO).size();
        long casillerosInactivos = Math.max(0, totalCasilleros - casillerosDisponibles - casillerosOcupados);

        List<Alquiler> alquileres = alquilerService.listarAlquileres();
        long activos = alquileres.stream()
                .filter(a -> a.getEstado() == EstadoAlquiler.ACTIVO)
                .count();
        List<DeudaService.ResumenDeudaAlquiler> resumenes = deudaService.resumirDeudasAlquileres(alquileres);

        BigDecimal totalPactado = new BigDecimal("0.00");
        BigDecimal totalRecaudado = new BigDecimal("0.00");
        BigDecimal deudaPendienteTotal = new BigDecimal("0.00");
        long alquileresConDeuda = 0;

        for (DeudaService.ResumenDeudaAlquiler r : resumenes) {
            totalPactado = totalPactado.add(r.importePactado());
            totalRecaudado = totalRecaudado.add(r.totalPagado());
            deudaPendienteTotal = deudaPendienteTotal.add(r.deudaPendiente());
            if (r.deudaPendiente().compareTo(BigDecimal.ZERO) > 0) {
                alquileresConDeuda++;
            }
        }

        int porcentajeCobrado = 0;
        int porcentajePendiente = 0;
        if (totalPactado.compareTo(BigDecimal.ZERO) > 0) {
            porcentajeCobrado = totalRecaudado
                    .multiply(new BigDecimal("100"))
                    .divide(totalPactado, 0, RoundingMode.HALF_UP)
                    .intValue();
            porcentajePendiente = Math.max(0, 100 - porcentajeCobrado);
        }

        int porcentajeOcupados = 0;
        int porcentajeDisponibles = 0;
        if (totalCasilleros > 0) {
            porcentajeOcupados = (int) Math.round(casillerosOcupados * 100.0 / totalCasilleros);
            porcentajeDisponibles = (int) Math.round(casillerosDisponibles * 100.0 / totalCasilleros);
        }

        List<DeudaService.ResumenDeudaAlquiler> alquileresPendientes = resumenes.stream()
                .filter(r -> r.deudaPendiente().compareTo(BigDecimal.ZERO) > 0)
                .limit(5)
                .toList();

        model.addAttribute("fechaHoraActual", LocalDateTime.now());
        model.addAttribute("totalEstudiantes", totalEstudiantes);
        model.addAttribute("totalCasilleros", totalCasilleros);
        model.addAttribute("casillerosDisponibles", casillerosDisponibles);
        model.addAttribute("casillerosOcupados", casillerosOcupados);
        model.addAttribute("casillerosInactivos", casillerosInactivos);
        model.addAttribute("alquileresActivos", activos);
        model.addAttribute("alquileresConDeuda", alquileresConDeuda);
        model.addAttribute("totalPactado", totalPactado);
        model.addAttribute("totalRecaudado", totalRecaudado);
        model.addAttribute("deudaPendienteTotal", deudaPendienteTotal);
        model.addAttribute("porcentajeCobrado", porcentajeCobrado);
        model.addAttribute("porcentajePendiente", porcentajePendiente);
        model.addAttribute("porcentajeOcupados", porcentajeOcupados);
        model.addAttribute("porcentajeDisponibles", porcentajeDisponibles);
        model.addAttribute("alquileresPendientes", alquileresPendientes);
        return "index";
    }
}
