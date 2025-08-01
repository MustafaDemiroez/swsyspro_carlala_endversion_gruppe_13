package com.swsyspro.carlala.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.swsyspro.carlala.config.NoSecurityConfig;
import com.swsyspro.carlala.data.Nutzer;
import com.swsyspro.carlala.helper.wrapper.RegistrierungWrapper;
import com.swsyspro.carlala.security.JwtUtil;
import com.swsyspro.carlala.service.NutzerService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RegistrierungController.class)
@Import(NoSecurityConfig.class)
@ActiveProfiles("TestConfig")
public class RegistrierungControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private NutzerService nutzerService;

    @MockBean
    private BCryptPasswordEncoder passwordEncoder;

    @MockBean
    private JwtUtil jwtUtil;

    @Test
    void testGetRegistrierungPage_ReturnsMessage() throws Exception {
        mockMvc.perform(get("/auth/registrierung"))
                .andExpect(status().isOk())
                .andExpect(content().string("Hier können sich neue Kunden registrieren"));
    }

    @Test
    void testPostRegistrierung_Success() throws Exception {
        RegistrierungWrapper wrapper = new RegistrierungWrapper();
        wrapper.setEmail("max@example.com");
        wrapper.setPasswort("meinPasswort");
        wrapper.setVorname("Max");
        wrapper.setNachname("Mustermann");
        wrapper.setFuehrerscheinNr("FS123456");
        wrapper.setPersoNr("PN123456");
        wrapper.setTelefonNr("0123456789");

        when(passwordEncoder.encode("meinPasswort")).thenReturn("hashedPasswort");
        when(nutzerService.neueNutzer(any(Nutzer.class))).thenReturn(true);

        mockMvc.perform(post("/auth/registrierung")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(wrapper)))
                .andExpect(status().isOk())
                .andExpect(content().string("Erfolgreiche Registrierung"));
    }

    @Test
    void testPostRegistrierung_Failure() throws Exception {
        RegistrierungWrapper wrapper = new RegistrierungWrapper();
        wrapper.setEmail("max@example.com");
        wrapper.setPasswort("meinPasswort");
        wrapper.setVorname("Max");
        wrapper.setNachname("Mustermann");
        wrapper.setFuehrerscheinNr("FS123456");
        wrapper.setPersoNr("PN123456");
        wrapper.setTelefonNr("0123456789");

        when(passwordEncoder.encode("meinPasswort")).thenReturn("hashedPasswort");
        when(nutzerService.neueNutzer(any(Nutzer.class))).thenReturn(false);

        mockMvc.perform(post("/auth/registrierung")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(wrapper)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Es ist ein Fehler aufgetreten"));
    }
}
