package com.swsyspro.carlala.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.swsyspro.carlala.config.NoSecurityConfig;
import com.swsyspro.carlala.helper.wrapper.LoginDatenWrapper;
import com.swsyspro.carlala.security.JwtUtil;
import com.swsyspro.carlala.service.LoginService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(LoginController.class)
@Import(NoSecurityConfig.class)
@ActiveProfiles("TestConfig")
public class LoginControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private LoginService loginService;

    @MockBean
    private BCryptPasswordEncoder bCryptPasswordEncoder;

    @MockBean
    private JwtUtil jwtUtil;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testGetLogin() throws Exception {
        mockMvc.perform(get("/auth/login"))
                .andExpect(status().isOk())
                .andExpect(content().string("Hier kommt die Login-Seite"));
    }

    @Test
    void testPostLogin() throws Exception {
        String email = "test@example.com";
        String passwort = "geheim";
        String token = "fake-jwt-token";

        LoginDatenWrapper loginDaten = new LoginDatenWrapper();
        loginDaten.setEmail(email);
        loginDaten.setPasswort(passwort);

        when(loginService.nutzerAnmelden(email, passwort)).thenReturn(token);

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginDaten)))
                .andExpect(status().isOk())
                .andExpect(content().string(token));
    }
}
