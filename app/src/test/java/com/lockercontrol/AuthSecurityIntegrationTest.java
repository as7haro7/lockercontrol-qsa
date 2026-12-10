package com.lockercontrol;

import com.lockercontrol.model.Usuario;
import com.lockercontrol.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthSecurityIntegrationTest {

    private static final String TEST_USER = "encargado_test";
    private static final String TEST_PASS = "ClaveSintetica#2026";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        usuarioRepository.findByUsername(TEST_USER).orElseGet(() ->
                usuarioRepository.save(new Usuario(
                        TEST_USER,
                        passwordEncoder.encode(TEST_PASS),
                        "Encargado Sintetico",
                        "ENCARGADO",
                        true
                ))
        );
    }

    @Test
    void cpCn01_inicioSesionValidoCreaSesionYRedirigeAPanel() throws Exception {
        Usuario stored = usuarioRepository.findByUsername(TEST_USER).orElseThrow();
        assertThat(stored.getPasswordHash()).startsWith("$2");
        assertThat(passwordEncoder.matches(TEST_PASS, stored.getPasswordHash())).isTrue();

        MvcResult loginResult = mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("username", TEST_USER)
                        .param("password", TEST_PASS))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"))
                .andReturn();

        MockHttpSession session = (MockHttpSession) loginResult.getRequest().getSession(false);
        assertThat(session).isNotNull();

        mockMvc.perform(get("/").session(session))
                .andExpect(status().isOk());
    }

    @Test
    void cpCn02_accesoSinSesionYCredencialesInvalidasRedirigenALogin() throws Exception {
        mockMvc.perform(get("/estudiantes"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));

        mockMvc.perform(get("/deudas"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));

        mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("username", TEST_USER)
                        .param("password", "ClaveIncorrecta"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?error"));
    }

    @Test
    void cpCn03_peticionPostSinTokenCsrfRechazadaCon403() throws Exception {
        MvcResult loginResult = mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("username", TEST_USER)
                        .param("password", TEST_PASS))
                .andExpect(status().is3xxRedirection())
                .andReturn();

        MockHttpSession session = (MockHttpSession) loginResult.getRequest().getSession(false);

        mockMvc.perform(post("/estudiantes").session(session))
                .andExpect(status().isForbidden());
    }

    @Test
    void logoutInvalidaSesionYH2ConsoleNoExpuesta() throws Exception {
        MvcResult loginResult = mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("username", TEST_USER)
                        .param("password", TEST_PASS))
                .andExpect(status().is3xxRedirection())
                .andReturn();

        MockHttpSession session = (MockHttpSession) loginResult.getRequest().getSession(false);

        mockMvc.perform(get("/h2-console").session(session))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/logout").session(session).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?logout"));

        mockMvc.perform(get("/").session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }
}
