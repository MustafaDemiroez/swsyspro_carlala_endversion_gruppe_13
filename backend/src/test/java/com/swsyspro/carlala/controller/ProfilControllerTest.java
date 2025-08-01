package com.swsyspro.carlala.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.swsyspro.carlala.config.NoSecurityConfig;
import com.swsyspro.carlala.data.Nutzer;
import com.swsyspro.carlala.helper.datentypen.NutzerTyp;
import com.swsyspro.carlala.helper.wrapper.NutzerLoeschenWrapper;
import com.swsyspro.carlala.helper.wrapper.NutzerUpdateWrapper;
import com.swsyspro.carlala.security.JwtUtil;
import com.swsyspro.carlala.service.NutzerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;


import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(value = ProfilController.class)
@Import(NoSecurityConfig.class)
@ActiveProfiles("TestConfig")
public class ProfilControllerTest {

    private static final Long TEST_USER_ID = 1L;
    private static final String VALID_TOKEN = "valid_token";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private NutzerService nutzerService;

    @MockBean
    private JwtUtil jwtUtil;

    private TestingAuthenticationToken testAuth;

    @BeforeEach
    void setUp() {
        testAuth = new TestingAuthenticationToken(TEST_USER_ID, null, "ROLE_KUNDE");
        SecurityContextHolder.getContext().setAuthentication(testAuth);
    }

    @Test
    void testGetNutzerProfil_ReturnsUser() throws Exception {
        Nutzer nutzer = Nutzer.builder()
                .nutzerId(TEST_USER_ID)
                .nutzerArt(NutzerTyp.KUNDE)
                .email("test@mail.com")
                .nachname("Test")
                .vorname("Junit")
                .telefonNr("+491234567890")
                .persoNr("1234567890")
                .fuehrerscheinNr("FS123456")
                .build();

        when(nutzerService.gebeNutzerProfil(TEST_USER_ID)).thenReturn(nutzer);

        mockMvc.perform(get("/profil")
                        .with(authentication(testAuth)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.email").value("test@mail.com"))
                .andExpect(jsonPath("$.nachname").value("Test"));
    }

    @Test
    void testUpdateNutzerDaten_Success() throws Exception {
        NutzerUpdateWrapper wrapper = new NutzerUpdateWrapper();
        wrapper.setEmail("neu@mail.com");
        wrapper.setTelefonNr("0123456789");

        when(nutzerService.updateNutzer(any(NutzerUpdateWrapper.class), eq(TEST_USER_ID))).thenReturn(true);

        mockMvc.perform(post("/profil/update")
                        .with(authentication(testAuth))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(wrapper)))
                .andExpect(status().isOk())
                .andExpect(content().string("Die Nutzerdaten wurden erfolgreich aktualisiert!"));
    }

    @Test
    void testUpdateNutzerDaten_Failure() throws Exception {
        NutzerUpdateWrapper wrapper = new NutzerUpdateWrapper();
        wrapper.setEmail("fehlerhaft@mail.com");

        when(nutzerService.updateNutzer(any(NutzerUpdateWrapper.class), eq(TEST_USER_ID))).thenReturn(false);

        mockMvc.perform(post("/profil/update")
                        .with(authentication(testAuth))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(wrapper)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Es ist ein Fehler aufgetreten"));
    }

    @Test
    void testPostAccountLoeschen_Success() throws Exception {
        NutzerLoeschenWrapper wrapper = new NutzerLoeschenWrapper();
        wrapper.setPasswort("geheimesPasswort");

        when(nutzerService.loescheEigenenNutzer(any(NutzerLoeschenWrapper.class), eq(VALID_TOKEN))).thenReturn(true);

        mockMvc.perform(delete("/profil/loeschen")
                        .header("Authorization", "Bearer " + VALID_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(wrapper)))
                .andExpect(status().isOk())
                .andExpect(content().string("Ihr Account wurde geloescht"));
    }

    @Test
    void testPostAccountLoeschen_Failure() throws Exception {
        NutzerLoeschenWrapper wrapper = new NutzerLoeschenWrapper();
        wrapper.setPasswort("falschesPasswort");

        when(nutzerService.loescheEigenenNutzer(any(NutzerLoeschenWrapper.class), eq(VALID_TOKEN))).thenReturn(false);

        mockMvc.perform(delete("/profil/loeschen")
                        .header("Authorization", "Bearer " + VALID_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(wrapper)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Ihr Account konnte nicht geloescht werden"));
    }
}
