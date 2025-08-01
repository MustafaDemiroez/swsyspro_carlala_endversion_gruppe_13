package com.swsyspro.carlala.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.swsyspro.carlala.config.NoSecurityConfig;
import com.swsyspro.carlala.data.Tarif;
import com.swsyspro.carlala.helper.datentypen.TarifTyp;
import com.swsyspro.carlala.helper.wrapper.TarifAuswahlWrapper;
import com.swsyspro.carlala.security.JwtUtil;
import com.swsyspro.carlala.service.TarifService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TarifController.class)
@Import(NoSecurityConfig.class)  // falls Security deaktiviert sein soll
@ActiveProfiles("TestConfig")
public class TarifControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TarifService tarifService;

    @MockBean
    private JwtUtil jwtUtil;

    @Autowired
    private ObjectMapper objectMapper;

    private final String VALID_JWT = "Bearer valid.jwt.token";

    @Test
    void testGetTarife() throws Exception {
        mockMvc.perform(get("/tarife"))
                .andExpect(status().isOk())
                .andExpect(content().string("Alle Möglichen Tarife"));
    }

    @Test
    void testGetTarifAuswahl() throws Exception {
        List<Tarif> tarife = Arrays.asList(new Tarif(), new Tarif());
        when(tarifService.alleTarife()).thenReturn(tarife);

        mockMvc.perform(get("/tarife/auswahl"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void testPostTarifAuswahl_Erfolgreich() throws Exception {
        TarifAuswahlWrapper wrapper = new TarifAuswahlWrapper();
        wrapper.setTarifArt(TarifTyp.BASIC);

        long nutzerId = 42L;

        when(jwtUtil.extractUserNutzerId("valid.jwt.token")).thenReturn((int) nutzerId);
        when(tarifService.wechselTarif(nutzerId, TarifTyp.BASIC)).thenReturn(true);

        mockMvc.perform(post("/tarife/auswahl")
                        .header("Authorization", VALID_JWT)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(wrapper)))
                .andExpect(status().isOk())
                .andExpect(content().string("Ein Tarif wurde ausgewaehlt"));
    }

    @Test
    void testPostTarifAuswahl_Fehlerhaft() throws Exception {
        TarifAuswahlWrapper wrapper = new TarifAuswahlWrapper();
        wrapper.setTarifArt(TarifTyp.KLASSIK);

        long nutzerId = 42L;

        when(jwtUtil.extractUserNutzerId("valid.jwt.token")).thenReturn((int) nutzerId);
        when(tarifService.wechselTarif(nutzerId, TarifTyp.KLASSIK)).thenReturn(false);

        mockMvc.perform(post("/tarife/auswahl")
                        .header("Authorization", VALID_JWT)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(wrapper)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Es ist ein Fehler aufgetreten"));
    }
}
