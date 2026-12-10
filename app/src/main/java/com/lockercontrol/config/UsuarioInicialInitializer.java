package com.lockercontrol.config;

import com.lockercontrol.model.Usuario;
import com.lockercontrol.repository.UsuarioRepository;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * Crea el usuario inicial del encargado solo cuando se configura por variable de entorno.
 */
@Component
public class UsuarioInicialInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(UsuarioInicialInitializer.class);

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final String username;
    private final String rawPassword;
    private final String nombreCompleto;

    public UsuarioInicialInitializer(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            @Value("${lockercontrol.admin.username:encargado}") String username,
            @Value("${lockercontrol.admin.password:}") String rawPassword,
            @Value("${lockercontrol.admin.nombre:Encargado de Casilleros}") String nombreCompleto) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.username = username;
        this.rawPassword = rawPassword;
        this.nombreCompleto = nombreCompleto;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (StringUtils.hasText(rawPassword)) {
            String nombreUsuario = username.trim().toLowerCase(Locale.ROOT);
            if (usuarioRepository.findByUsername(nombreUsuario).isEmpty()) {
                Usuario usuario = new Usuario(
                        nombreUsuario,
                        passwordEncoder.encode(rawPassword),
                        nombreCompleto,
                        "ADMIN",
                        true
                );
                usuarioRepository.save(usuario);
                log.info("Usuario inicial ADMIN '{}' registrado con hash BCrypt.", nombreUsuario);
            }
            return;
        }
        if (usuarioRepository.count() == 0) {
            log.warn("No hay usuarios registrados y LOCKER_ADMIN_PASSWORD no esta definida; configure LOCKER_ADMIN_USER y LOCKER_ADMIN_PASSWORD para crear el usuario inicial.");
        }
    }
}
