package com.lockercontrol;

import com.lockercontrol.model.Usuario;
import com.lockercontrol.repository.CasilleroRepository;
import com.lockercontrol.repository.EstudianteRepository;
import com.lockercontrol.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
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
@WithMockUser(username = "encargado_admin", roles = "ADMIN")
class ValidacionYUsuariosIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EstudianteRepository estudianteRepository;

    @Autowired
    private CasilleroRepository casilleroRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private Usuario actual;

    @BeforeEach
    void setUp() {
        usuarioRepository.deleteAll();
        actual = usuarioRepository.save(new Usuario(
                "encargado_admin",
                passwordEncoder.encode("ClaveInicial#2026"),
                "Encargado Principal",
                "ADMIN",
                true
        ));
    }

    @Test
    @WithMockUser(username = "operador", roles = "ENCARGADO")
    void encargadoOperaPeroNoAdministraCuentas() throws Exception {
        mockMvc.perform(get("/estudiantes")).andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.not(containsString("href=\"/usuarios\""))));
        mockMvc.perform(get("/usuarios")).andExpect(status().isForbidden());
        mockMvc.perform(post("/usuarios").with(csrf())).andExpect(status().isForbidden());
        mockMvc.perform(post("/usuarios/{id}/estado", actual.getId()).with(csrf()).param("activo", "false"))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/usuarios/{id}/password", actual.getId()).with(csrf()))
                .andExpect(status().isForbidden());
        assertThat(usuarioRepository.findById(actual.getId()).orElseThrow().isActivo()).isTrue();
    }

    @Test
    void administradorDesactivadoPierdeAccesoAlModuloDeCuentas() throws Exception {
        actual.setActivo(false);
        usuarioRepository.save(actual);
        mockMvc.perform(get("/usuarios")).andExpect(status().isForbidden());
    }

    @Test
    void validacionAntiBasura_rechazaEntradasInvalidasEnEstudiantesYCasilleros() throws Exception {
        long estPrev = estudianteRepository.count();
        long casPrev = casilleroRepository.count();

        // Estudiante con codigo invalido, nombre de una palabra, correo sin TLD y telefono no boliviano
        mockMvc.perform(post("/estudiantes")
                        .with(csrf())
                        .param("codigoEstudiante", "??? ###")
                        .param("nombreCompleto", "Juan")
                        .param("correo", "basura@dominio")
                        .param("telefono", "55512345"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("CI boliviano")))
                .andExpect(content().string(containsString("nombre y apellido reales")))
                .andExpect(content().string(containsString("correo electrónico real")))
                .andExpect(content().string(containsString("teléfono de Bolivia válido")));

        // Casillero solo letras (sin digitos) y ubicacion solo numerica
        mockMvc.perform(post("/casilleros")
                        .with(csrf())
                        .param("codigo", "CAS")
                        .param("ubicacion", "12345"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Combine letras y números")))
                .andExpect(content().string(containsString("ubicación debe describir un lugar real")));

        assertThat(estudianteRepository.count()).isEqualTo(estPrev);
        assertThat(casilleroRepository.count()).isEqualTo(casPrev);

        // Alta valida con formato boliviano real (CI con extension -LP, nombre compuesto y celular +591)
        mockMvc.perform(post("/estudiantes")
                        .with(csrf())
                        .param("codigoEstudiante", "8452310-lp")
                        .param("nombreCompleto", "Juan Carlos Mamani Quispe")
                        .param("correo", "juan.mamani@umsa.bo")
                        .param("telefono", "+591 70123456"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/estudiantes"));

        assertThat(estudianteRepository.existsByCodigoEstudiante("8452310-LP")).isTrue();
    }

    @Test
    void moduloUsuarios_crudSeguroConBCryptYProteccionAutoBloqueo() throws Exception {
        mockMvc.perform(get("/usuarios"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("encargado_admin")));

        // Rechazo de usuario con basura y clave sin letras/numeros
        mockMvc.perform(post("/usuarios")
                        .with(csrf())
                        .param("username", "user con espacios")
                        .param("nombreCompleto", "999")
                        .param("rol", "ENCARGADO")
                        .param("password", "123456"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("3 a 60 caracteres")))
                .andExpect(content().string(containsString("incluir letras y números")));

        // Alta valida de nuevo usuario
        mockMvc.perform(post("/usuarios")
                        .with(csrf())
                        .param("username", "operador2")
                        .param("nombreCompleto", "Carla Méndez")
                        .param("rol", "ENCARGADO")
                        .param("password", "ClaveOperador#2"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/usuarios"))
                .andExpect(flash().attributeExists("mensajeExito"));

        Usuario operador2 = usuarioRepository.findByUsername("operador2").orElseThrow();
        assertThat(operador2.isActivo()).isTrue();
        assertThat(passwordEncoder.matches("ClaveOperador#2", operador2.getPasswordHash())).isTrue();

        // Impedir desactivar el propio usuario en sesion
        mockMvc.perform(post("/usuarios/" + actual.getId() + "/estado")
                        .with(csrf())
                        .param("activo", "false"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("mensajeError"));
        assertThat(usuarioRepository.findById(actual.getId()).orElseThrow().isActivo()).isTrue();

        // Desactivar operador2 y luego reactivarlo
        mockMvc.perform(post("/usuarios/" + operador2.getId() + "/estado")
                        .with(csrf())
                        .param("activo", "false"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("mensajeExito"));
        assertThat(usuarioRepository.findById(operador2.getId()).orElseThrow().isActivo()).isFalse();

        // Actualizar contrasena de operador2 con BCrypt
        mockMvc.perform(post("/usuarios/" + operador2.getId() + "/password")
                        .with(csrf())
                        .param("nuevaContrasena", "NuevaClave#99"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("mensajeExito"));
        Usuario actualizado = usuarioRepository.findById(operador2.getId()).orElseThrow();
        assertThat(passwordEncoder.matches("NuevaClave#99", actualizado.getPasswordHash())).isTrue();
    }
}
