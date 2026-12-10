package com.lockercontrol.controller;

import com.lockercontrol.model.Usuario;
import com.lockercontrol.service.ReglaNegocioException;
import com.lockercontrol.service.UsuarioService;
import jakarta.validation.Valid;
import java.security.Principal;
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

/**
 * Controlador MVC para administracion de cuentas de acceso (seguridad operativa).
 */
@Controller
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public String listar(Model model) {
        if (!model.containsAttribute("usuarioForm")) {
            model.addAttribute("usuarioForm", new UsuarioForm());
        }
        model.addAttribute("usuarios", usuarioService.listarUsuarios());
        model.addAttribute("abrirModal", false);
        return "usuarios";
    }

    @PostMapping
    public String registrar(
            @Valid @ModelAttribute("usuarioForm") UsuarioForm form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("usuarios", usuarioService.listarUsuarios());
            model.addAttribute("abrirModal", true);
            return "usuarios";
        }
        try {
            Usuario creado = usuarioService.registrarUsuario(
                    form.getUsername(),
                    form.getPassword(),
                    form.getNombreCompleto(),
                    form.getRol()
            );
            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "Usuario '" + creado.getUsername() + "' registrado correctamente."
            );
            return "redirect:/usuarios";
        } catch (ReglaNegocioException ex) {
            model.addAttribute("mensajeError", ex.getMessage());
            model.addAttribute("usuarios", usuarioService.listarUsuarios());
            model.addAttribute("abrirModal", true);
            return "usuarios";
        }
    }

    @PostMapping("/{id}/estado")
    public String cambiarEstado(
            @PathVariable Long id,
            @RequestParam("activo") boolean activo,
            Principal principal,
            RedirectAttributes redirectAttributes) {
        try {
            Usuario actualizado = usuarioService.cambiarEstado(
                    id,
                    activo,
                    principal != null ? principal.getName() : ""
            );
            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "Usuario '" + actualizado.getUsername() + "' "
                            + (actualizado.isActivo() ? "activado." : "desactivado.")
            );
        } catch (ReglaNegocioException ex) {
            redirectAttributes.addFlashAttribute("mensajeError", ex.getMessage());
        }
        return "redirect:/usuarios";
    }

    @PostMapping("/{id}/password")
    public String cambiarContrasena(
            @PathVariable Long id,
            @RequestParam("nuevaContrasena") String nuevaContrasena,
            RedirectAttributes redirectAttributes) {
        try {
            usuarioService.cambiarContrasena(id, nuevaContrasena);
            redirectAttributes.addFlashAttribute("mensajeExito", "Contraseña actualizada correctamente.");
        } catch (ReglaNegocioException ex) {
            redirectAttributes.addFlashAttribute("mensajeError", ex.getMessage());
        }
        return "redirect:/usuarios";
    }
}
