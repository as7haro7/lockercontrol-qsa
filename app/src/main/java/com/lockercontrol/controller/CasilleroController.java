package com.lockercontrol.controller;

import com.lockercontrol.model.Casillero;
import com.lockercontrol.model.EstadoCasillero;
import com.lockercontrol.service.CasilleroService;
import com.lockercontrol.service.ReglaNegocioException;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/casilleros")
public class CasilleroController {

    private final CasilleroService casilleroService;

    public CasilleroController(CasilleroService casilleroService) {
        this.casilleroService = casilleroService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("casilleroForm", new CasilleroForm());
        return mostrarListado(model, false);
    }

    @GetMapping("/{id}/editar")
    public String prepararEdicion(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            Casillero casillero = casilleroService.buscarPorId(id);
            CasilleroForm form = new CasilleroForm();
            form.setCodigo(casillero.getCodigo());
            form.setUbicacion(casillero.getUbicacion());
            model.addAttribute("casilleroForm", form);
            model.addAttribute("editandoId", id);
            return mostrarListado(model, true);
        } catch (ReglaNegocioException ex) {
            redirectAttributes.addFlashAttribute("mensajeError", ex.getMessage());
            return "redirect:/casilleros";
        }
    }

    @PostMapping({"", "/{id}/editar"})
    public String guardar(
            @PathVariable(required = false) Long id,
            @Valid @ModelAttribute("casilleroForm") CasilleroForm form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        model.addAttribute("editandoId", id);
        if (bindingResult.hasErrors()) {
            return mostrarListado(model, true);
        }
        try {
            Casillero datos = new Casillero(
                    form.getCodigo(),
                    form.getUbicacion(),
                    EstadoCasillero.DISPONIBLE
            );
            Casillero guardado = id == null ? casilleroService.registrarCasillero(datos)
                    : casilleroService.editar(id, datos);
            String resultado = id == null ? " registrado con estado DISPONIBLE." : " actualizado correctamente.";
            redirectAttributes.addFlashAttribute("mensajeExito", "Casillero '" + guardado.getCodigo() + "'" + resultado);
            return "redirect:/casilleros";
        } catch (ReglaNegocioException ex) {
            model.addAttribute("mensajeError", ex.getMessage());
        } catch (DataIntegrityViolationException ex) {
            model.addAttribute("mensajeError", "No se pudo guardar. Comprueba que el código sea único.");
        }
        return mostrarListado(model, true);
    }

    @PostMapping("/{id}/estado")
    public String cambiarEstado(@PathVariable Long id, @RequestParam boolean activo,
            RedirectAttributes redirectAttributes) {
        try {
            casilleroService.cambiarEstado(id, activo);
            redirectAttributes.addFlashAttribute("mensajeExito", activo ? "Casillero activado." : "Casillero desactivado.");
        } catch (ReglaNegocioException ex) {
            redirectAttributes.addFlashAttribute("mensajeError", ex.getMessage());
        }
        return "redirect:/casilleros";
    }

    private String mostrarListado(Model model, boolean abrirModal) {
        model.addAttribute("casilleros", casilleroService.listarCasilleros());
        model.addAttribute("abrirModal", abrirModal);
        return "casilleros";
    }
}
