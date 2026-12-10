package com.lockercontrol.service;

import com.lockercontrol.model.Usuario;
import com.lockercontrol.repository.UsuarioRepository;
import java.util.List;
import java.util.Set;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Logica de negocio para administracion de cuentas autorizadas (BCrypt).
 */
@Service
public class UsuarioService {

    private static final Set<String> ROLES_PERMITIDOS = Set.of("ENCARGADO", "ADMIN");

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<Usuario> listarUsuarios() {
        return usuarioRepository.findAll(Sort.by(Sort.Direction.ASC, "username"));
    }

    @Transactional
    public Usuario registrarUsuario(String usernameRaw, String passwordRaw, String nombreRaw, String rolRaw) {
        String username = ValidacionUtil.validarUsername(usernameRaw).toLowerCase();
        String password = ValidacionUtil.validarPassword(passwordRaw);
        String nombre = ValidacionUtil.validarNombre(nombreRaw, "nombre completo");
        String rol = normalizarRol(rolRaw);

        if (usuarioRepository.existsByUsername(username)) {
            throw new ReglaNegocioException("Ya existe un usuario con el identificador '" + username + "'.");
        }

        Usuario nuevo = new Usuario(
                username,
                passwordEncoder.encode(password),
                nombre,
                rol,
                true
        );
        return usuarioRepository.save(nuevo);
    }

    @Transactional
    public Usuario cambiarEstado(Long usuarioId, boolean activo, String usernameActual) {
        if (usuarioId == null) {
            throw new ReglaNegocioException("Debe seleccionar un usuario válido.");
        }
        List<Usuario> administradores = usuarioRepository.findByRolOrderByIdAsc("ADMIN");
        Usuario usuario = administradores.stream().filter(admin -> admin.getId().equals(usuarioId)).findFirst()
                .or(() -> usuarioRepository.findByIdForUpdate(usuarioId))
                .orElseThrow(() -> new ReglaNegocioException("El usuario solicitado no existe."));

        if (!activo && usuario.getUsername().equals(usernameActual)) {
            throw new ReglaNegocioException("No puedes desactivar tu propio usuario mientras tienes sesión abierta.");
        }
        if (!activo && usuario.isActivo() && "ADMIN".equals(usuario.getRol())
                && administradores.stream().filter(Usuario::isActivo).count() <= 1) {
            throw new ReglaNegocioException("Debe permanecer al menos un administrador activo.");
        }

        usuario.setActivo(activo);
        return usuarioRepository.save(usuario);
    }

    @Transactional
    public void cambiarContrasena(Long usuarioId, String nuevaContrasena) {
        if (usuarioId == null) {
            throw new ReglaNegocioException("Debe seleccionar un usuario válido.");
        }
        String passwordValida = ValidacionUtil.validarPassword(nuevaContrasena);
        Usuario usuario = usuarioRepository.findByIdForUpdate(usuarioId)
                .orElseThrow(() -> new ReglaNegocioException("El usuario solicitado no existe."));

        usuario.setPasswordHash(passwordEncoder.encode(passwordValida));
        usuarioRepository.save(usuario);
    }

    private String normalizarRol(String rolRaw) {
        String rol = rolRaw == null ? "" : rolRaw.trim().toUpperCase();
        if (!ROLES_PERMITIDOS.contains(rol)) {
            throw new ReglaNegocioException("El rol seleccionado no es válido.");
        }
        return rol;
    }
}
