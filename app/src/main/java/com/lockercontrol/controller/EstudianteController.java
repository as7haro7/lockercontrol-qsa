package com.lockercontrol.controller;

import com.lockercontrol.model.Estudiante;
import com.lockercontrol.service.EstudianteService;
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
@RequestMapping("/estudiantes")
public class EstudianteController {

    private final EstudianteService estudianteService;

    public EstudianteController(EstudianteService estudianteService) {
        this.estudianteService = estudianteService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("estudianteForm", new EstudianteForm());
        return mostrarListado(model, false);
    }

    @GetMapping("/{id}/editar")
    public String prepararEdicion(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            Estudiante estudiante = estudianteService.buscarPorId(id);
            EstudianteForm form = new EstudianteForm();
            form.setCodigoEstudiante(estudiante.getCodigoEstudiante());
            form.setNombreCompleto(estudiante.getNombreCompleto());
            form.setCorreo(estudiante.getCorreo());
            form.setTelefono(estudiante.getTelefono());
            model.addAttribute("estudianteForm", form);
            model.addAttribute("editandoId", id);
            return mostrarListado(model, true);
        } catch (ReglaNegocioException ex) {
            redirectAttributes.addFlashAttribute("mensajeError", ex.getMessage());
            return "redirect:/estudiantes";
        }
    }

    @PostMapping({"", "/{id}/editar"})
    public String guardar(
            @PathVariable(required = false) Long id,
            @Valid @ModelAttribute("estudianteForm") EstudianteForm form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        model.addAttribute("editandoId", id);
        if (bindingResult.hasErrors()) {
            return mostrarListado(model, true);
        }
        try {
            Estudiante datos = new Estudiante(
                    form.getCodigoEstudiante(),
                    form.getNombreCompleto(),
                    form.getCorreo(),
                    form.getTelefono()
            );
            Estudiante guardado = id == null ? estudianteService.registrarEstudiante(datos)
                    : estudianteService.editar(id, datos);
            String resultado = id == null ? " registrado correctamente." : " actualizado correctamente.";
            redirectAttributes.addFlashAttribute("mensajeExito", "Estudiante '" + guardado.getCodigoEstudiante() + "'" + resultado);
            return "redirect:/estudiantes";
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
            estudianteService.cambiarEstado(id, activo);
            redirectAttributes.addFlashAttribute("mensajeExito", activo ? "Estudiante activado." : "Estudiante desactivado.");
        } catch (ReglaNegocioException ex) {
            redirectAttributes.addFlashAttribute("mensajeError", ex.getMessage());
        }
        return "redirect:/estudiantes";
    }

    private String mostrarListado(Model model, boolean abrirModal) {
        model.addAttribute("estudiantes", estudianteService.listarEstudiantes());
        model.addAttribute("abrirModal", abrirModal);
        return "estudiantes";
    }
}
