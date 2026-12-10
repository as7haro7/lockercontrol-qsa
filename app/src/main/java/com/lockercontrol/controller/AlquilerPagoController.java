package com.lockercontrol.controller;

import com.lockercontrol.model.Alquiler;
import com.lockercontrol.model.Estudiante;
import com.lockercontrol.model.Pago;
import com.lockercontrol.service.AlquilerService;
import com.lockercontrol.service.CasilleroService;
import com.lockercontrol.service.DeudaService;
import com.lockercontrol.service.EstudianteService;
import com.lockercontrol.service.PagoService;
import com.lockercontrol.service.ReglaNegocioException;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controlador MVC para asignacion de casilleros, pagos y consulta de deudas (CD-W04).
 */
@Controller
public class AlquilerPagoController {

    private final AlquilerService alquilerService;
    private final EstudianteService estudianteService;
    private final CasilleroService casilleroService;
    private final PagoService pagoService;
    private final DeudaService deudaService;

    public AlquilerPagoController(
            AlquilerService alquilerService,
            EstudianteService estudianteService,
            CasilleroService casilleroService,
            PagoService pagoService,
            DeudaService deudaService) {
        this.alquilerService = alquilerService;
        this.estudianteService = estudianteService;
        this.casilleroService = casilleroService;
        this.pagoService = pagoService;
        this.deudaService = deudaService;
    }

    @GetMapping("/alquileres")
    public String listarAlquileres(Model model) {
        if (!model.containsAttribute("alquilerForm")) {
            model.addAttribute("alquilerForm", new AlquilerForm());
        }
        model.addAttribute("abrirModal", false);
        cargarModeloAlquileres(model);
        return "alquileres";
    }

    @PostMapping("/alquileres")
    public String asignarCasillero(
            @Valid @ModelAttribute("alquilerForm") AlquilerForm form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("abrirModal", true);
            cargarModeloAlquileres(model);
            return "alquileres";
        }
        try {
            Alquiler alquiler = alquilerService.asignarCasillero(
                    form.getEstudianteId(),
                    form.getCasilleroId(),
                    form.getImportePactado(),
                    form.getFechaInicio(),
                    form.getFechaFin()
            );
            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "Alquiler #" + alquiler.getId() + " asignado al casillero '"
                            + alquiler.getCasillero().getCodigo() + "' por "
                            + alquiler.getImportePactado() + " BOB."
            );
            return "redirect:/alquileres";
        } catch (ReglaNegocioException ex) {
            model.addAttribute("mensajeError", ex.getMessage());
            model.addAttribute("abrirModal", true);
            cargarModeloAlquileres(model);
            return "alquileres";
        }
    }

    @PostMapping("/alquileres/{id}/finalizar")
    public String finalizar(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            boolean finalizado = alquilerService.finalizar(id);
            redirectAttributes.addFlashAttribute("mensajeExito", finalizado
                    ? "Alquiler finalizado. El casillero está disponible."
                    : "El alquiler ya estaba finalizado.");
            return "redirect:/alquileres/" + id + "/pagos";
        } catch (ReglaNegocioException ex) {
            redirectAttributes.addFlashAttribute("mensajeError", ex.getMessage());
            return "redirect:/alquileres";
        }
    }

    @GetMapping("/alquileres/{id}/pagos")
    public String verPagosAlquiler(
            @PathVariable Long id,
            Model model,
            RedirectAttributes redirectAttributes) {
        try {
            if (!model.containsAttribute("pagoForm")) {
                model.addAttribute("pagoForm", new PagoForm());
            }
            model.addAttribute("abrirModal", false);
            cargarModeloPagos(id, model);
            return "alquiler-pagos";
        } catch (ReglaNegocioException ex) {
            redirectAttributes.addFlashAttribute("mensajeError", ex.getMessage());
            return "redirect:/alquileres";
        }
    }

    @PostMapping("/alquileres/{id}/pagos")
    public String registrarPago(
            @PathVariable Long id,
            @Valid @ModelAttribute("pagoForm") PagoForm form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            try {
                model.addAttribute("abrirModal", true);
                cargarModeloPagos(id, model);
                return "alquiler-pagos";
            } catch (ReglaNegocioException ex) {
                redirectAttributes.addFlashAttribute("mensajeError", ex.getMessage());
                return "redirect:/alquileres";
            }
        }
        try {
            Pago pago = pagoService.registrarPago(id, form.getMonto(), form.getObservacion());
            BigDecimal deudaRestante = deudaService.calcularDeudaAlquiler(id);
            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "Pago de " + pago.getMonto() + " BOB registrado. Deuda restante: " + deudaRestante + " BOB."
            );
            return "redirect:/alquileres/" + id + "/pagos";
        } catch (ReglaNegocioException ex) {
            model.addAttribute("mensajeError", ex.getMessage());
            model.addAttribute("abrirModal", true);
            try {
                cargarModeloPagos(id, model);
                return "alquiler-pagos";
            } catch (ReglaNegocioException notFound) {
                redirectAttributes.addFlashAttribute("mensajeError", notFound.getMessage());
                return "redirect:/alquileres";
            }
        }
    }

    @GetMapping("/deudas")
    public String consultarDeudas(
            @RequestParam(name = "codigo", required = false) String codigo,
            Model model) {
        List<Alquiler> todosAlquileres = alquilerService.listarAlquileres();
        List<Estudiante> todosEstudiantes = estudianteService.listarEstudiantes();

        String codigoLimpio = StringUtils.hasText(codigo) ? codigo.trim() : "";
        model.addAttribute("codigoFiltro", codigoLimpio);
        model.addAttribute("busquedaSinResultados", false);

        if (StringUtils.hasText(codigoLimpio)) {
            Optional<Estudiante> encontrado = estudianteService.buscarPorCodigo(codigoLimpio);
            if (encontrado.isEmpty()) {
                model.addAttribute("busquedaSinResultados", true);
                model.addAttribute("resumenEstudiantes", List.of());
                model.addAttribute("resumenAlquileres", List.of());
                cargarResumenFinancieroDeudas(List.of(), List.of(), model);
                return "deudas";
            }
            Estudiante estudiante = encontrado.get();
            List<Alquiler> alquileresEstudiante = todosAlquileres.stream()
                    .filter(a -> a.getEstudiante().getId().equals(estudiante.getId()))
                    .toList();
            List<DeudaService.ResumenDeudaEstudiante> resumenEst = deudaService.resumirDeudasEstudiantes(List.of(estudiante));
            List<DeudaService.ResumenDeudaAlquiler> resumenAlq = deudaService.resumirDeudasAlquileres(alquileresEstudiante);
            model.addAttribute("estudianteConsultado", estudiante);
            model.addAttribute("resumenEstudiantes", resumenEst);
            model.addAttribute("resumenAlquileres", resumenAlq);
            cargarResumenFinancieroDeudas(resumenEst, resumenAlq, model);
            return "deudas";
        }

        List<DeudaService.ResumenDeudaEstudiante> resumenEst = deudaService.resumirDeudasEstudiantes(todosEstudiantes);
        List<DeudaService.ResumenDeudaAlquiler> resumenAlq = deudaService.resumirDeudasAlquileres(todosAlquileres);
        model.addAttribute("resumenEstudiantes", resumenEst);
        model.addAttribute("resumenAlquileres", resumenAlq);
        cargarResumenFinancieroDeudas(resumenEst, resumenAlq, model);
        return "deudas";
    }

    private void cargarResumenFinancieroDeudas(
            List<DeudaService.ResumenDeudaEstudiante> resumenEstudiantes,
            List<DeudaService.ResumenDeudaAlquiler> resumenAlquileres,
            Model model) {
        BigDecimal cero = new BigDecimal("0.00");
        BigDecimal totalPactado = resumenAlquileres.stream()
                .map(DeudaService.ResumenDeudaAlquiler::importePactado)
                .reduce(cero, BigDecimal::add);
        BigDecimal totalPagado = resumenAlquileres.stream()
                .map(DeudaService.ResumenDeudaAlquiler::totalPagado)
                .reduce(cero, BigDecimal::add);
        BigDecimal deudaTotal = resumenAlquileres.stream()
                .map(DeudaService.ResumenDeudaAlquiler::deudaPendiente)
                .reduce(cero, BigDecimal::add);
        long alquileresConDeuda = resumenAlquileres.stream()
                .filter(item -> item.deudaPendiente().signum() > 0)
                .count();
        long estudiantesConDeuda = resumenEstudiantes.stream()
                .filter(est -> est.deudaTotal().signum() > 0)
                .count();

        model.addAttribute("resumenTotalPactado", totalPactado);
        model.addAttribute("resumenTotalPagado", totalPagado);
        model.addAttribute("resumenDeudaTotal", deudaTotal);
        model.addAttribute("resumenAlquileresConDeuda", alquileresConDeuda);
        model.addAttribute("resumenEstudiantesConDeuda", estudiantesConDeuda);
    }

    private void cargarModeloAlquileres(Model model) {
        List<Alquiler> alquileres = alquilerService.listarAlquileres();
        model.addAttribute("estudiantes", estudianteService.listarActivos());
        model.addAttribute("casillerosDisponibles", casilleroService.listarDisponibles());
        model.addAttribute("alquileresResumen", deudaService.resumirDeudasAlquileres(alquileres));
    }

    private void cargarModeloPagos(Long alquilerId, Model model) {
        Alquiler alquiler = alquilerService.buscarPorId(alquilerId);
        BigDecimal totalPagado = deudaService.calcularTotalPagadoAlquiler(alquilerId);
        BigDecimal deudaPendiente = deudaService.calcularDeudaAlquiler(alquilerId);
        List<Pago> pagos = pagoService.listarPagosDeAlquiler(alquilerId);

        model.addAttribute("alquiler", alquiler);
        model.addAttribute("totalPagado", totalPagado);
        model.addAttribute("deudaPendiente", deudaPendiente);
        model.addAttribute("pagos", pagos);
    }
}
