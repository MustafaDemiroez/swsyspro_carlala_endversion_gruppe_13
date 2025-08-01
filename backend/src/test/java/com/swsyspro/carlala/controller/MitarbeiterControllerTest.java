package com.swsyspro.carlala.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.swsyspro.carlala.config.NoSecurityConfig;
import com.swsyspro.carlala.helper.datentypen.TarifTyp;
import com.swsyspro.carlala.helper.wrapper.FahrzeugEintragWrapper;
import com.swsyspro.carlala.helper.wrapper.TarifErzeugenWrapper;
import com.swsyspro.carlala.helper.wrapper.TarifLoeschenWrapper;
import com.swsyspro.carlala.security.JwtUtil;
import com.swsyspro.carlala.service.MitarbeiterService;
import com.swsyspro.carlala.service.TarifService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(MitarbeiterController.class)
@Import(NoSecurityConfig.class)
@ActiveProfiles("TestConfig")
public class MitarbeiterControllerTest {

    private static final String VALID_TOKEN = "valid_token";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private MitarbeiterService mitarbeiterService;

    @MockBean
    private TarifService tarifService;

    @MockBean
    private JwtUtil jwtUtil;

    @Test
    void testGetTarifPage_Authorized() throws Exception {
        when(jwtUtil.extractUserNutzerArt(VALID_TOKEN)).thenReturn("MITARBEITER");

        mockMvc.perform(get("/mitarbeiter/tarif")
                        .header("Authorization", "Bearer " + VALID_TOKEN))
                .andExpect(status().isOk())
                .andExpect(content().string("Hier kann der Mitarbeiter Tarife zur verfügung stellen"));
    }

    @Test
    void testGetTarifPage_Unauthorized() throws Exception {
        when(jwtUtil.extractUserNutzerArt(VALID_TOKEN)).thenReturn("KUNDE");

        mockMvc.perform(get("/mitarbeiter/tarif")
                        .header("Authorization", "Bearer " + VALID_TOKEN))
                .andExpect(status().isUnauthorized())
                .andExpect(content().string("Sie dürfen auf diese Seite nicht zugreifen"));
    }

    @Test
    void testPostTarifNeu_Erfolgreich() throws Exception {
        TarifErzeugenWrapper wrapper = new TarifErzeugenWrapper();
        wrapper.setTarifName("Wochenendtarif");
        wrapper.setTarifArt(TarifTyp.BASIC);
        wrapper.setBasisBetrag(4999L);
        wrapper.setKilometerZuschlag(20L);
        wrapper.setStudenZuschlag(100L);

        when(mitarbeiterService.neuenTarifErstellen(any(), anyString())).thenReturn(true);

        mockMvc.perform(post("/mitarbeiter/tarif/neu")
                        .header("Authorization", "Bearer " + VALID_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(wrapper)))
                .andExpect(status().isOk())
                .andExpect(content().string("Neuer Tarif wurde hinzugefügt"));
    }

    @Test
    void testPostTarifNeu_Failure() throws Exception {
        TarifErzeugenWrapper wrapper = new TarifErzeugenWrapper();
        wrapper.setTarifName("Wochenendtarif");
        wrapper.setTarifArt(TarifTyp.BASIC);
        wrapper.setBasisBetrag(4999L);
        wrapper.setKilometerZuschlag(20L);
        wrapper.setStudenZuschlag(100L);

        when(mitarbeiterService.neuenTarifErstellen(any(), anyString())).thenReturn(false);

        mockMvc.perform(post("/mitarbeiter/tarif/neu")
                        .header("Authorization", "Bearer " + VALID_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(wrapper)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Es ist ein Fehler aufgetreten"));
    }

    @Test
    void testPostTarifLoeschen_Erfolgreich() throws Exception {
        TarifLoeschenWrapper wrapper = new TarifLoeschenWrapper();
        wrapper.setTarifArt(TarifTyp.BASIC);

        when(tarifService.loescheTarif(TarifTyp.BASIC, VALID_TOKEN)).thenReturn(true);

        mockMvc.perform(delete("/mitarbeiter/tarif/loeschen")
                        .header("Authorization", "Bearer " + VALID_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(wrapper)))
                .andExpect(status().isOk())
                .andExpect(content().string("Tarif wurde geloescht"));
    }

    @Test
    void testPostTarifLoeschen_Failure() throws Exception {
        TarifLoeschenWrapper wrapper = new TarifLoeschenWrapper();
        wrapper.setTarifArt(TarifTyp.BASIC);

        when(tarifService.loescheTarif(TarifTyp.BASIC, VALID_TOKEN)).thenReturn(false);

        mockMvc.perform(delete("/mitarbeiter/tarif/loeschen")
                        .header("Authorization", "Bearer " + VALID_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(wrapper)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Es ist ein Fehler aufgetreten"));
    }

    @Test
    void testGetAdminFahrzeugePage_Authorized() throws Exception {
        when(jwtUtil.extractUserNutzerArt(VALID_TOKEN)).thenReturn("MITARBEITER");

        mockMvc.perform(get("/mitarbeiter/fahrzeuge")
                        .header("Authorization", "Bearer " + VALID_TOKEN))
                .andExpect(status().isOk())
                .andExpect(content().string("Hier kann der Admin Fahreuge eintragen"));
    }

    @Test
    void testGetAdminFahrzeugePage_Unauthorized() throws Exception {
        when(jwtUtil.extractUserNutzerArt(VALID_TOKEN)).thenReturn("KUNDE");

        mockMvc.perform(get("/mitarbeiter/fahrzeuge")
                        .header("Authorization", "Bearer " + VALID_TOKEN))
                .andExpect(status().isUnauthorized())
                .andExpect(content().string("Sie dürfen auf diese Seite nicht zugreifen"));
    }

    @Test
    void testPostFahrzeugeHinzufuegen_Success() throws Exception {
        FahrzeugEintragWrapper wrapper = new FahrzeugEintragWrapper();
        wrapper.setMarke("BMW");
        wrapper.setModell("X5");
        wrapper.setVerfuegbar(true);
        wrapper.setPreis(50000L);
        wrapper.setSitzPlaetze(5L);
        wrapper.setKilometerStand(15000L);
        wrapper.setFarbe("Schwarz");
        wrapper.setSchaeden(false);
        wrapper.setBildpfad("/images/bmw-x5.jpg");

        when(mitarbeiterService.neuesFahrzeugEintragen(any(), anyString())).thenReturn(true);

        mockMvc.perform(post("/mitarbeiter/fahrzeuge")
                        .header("Authorization", "Bearer " + VALID_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(wrapper)))
                .andExpect(status().isOk())
                .andExpect(content().string("Neues Fahrzeug wurde eingetragen!"));
    }

    @Test
    void testPostFahrzeugeHinzufuegen_Failure() throws Exception {
        FahrzeugEintragWrapper wrapper = new FahrzeugEintragWrapper();
        wrapper.setMarke("BMW");
        wrapper.setModell("X5");
        wrapper.setVerfuegbar(true);
        wrapper.setPreis(50000L);
        wrapper.setSitzPlaetze(5L);
        wrapper.setKilometerStand(15000L);
        wrapper.setFarbe("Schwarz");
        wrapper.setSchaeden(false);
        wrapper.setBildpfad("/images/bmw-x5.jpg");

        when(mitarbeiterService.neuesFahrzeugEintragen(any(), anyString())).thenReturn(false);

        mockMvc.perform(post("/mitarbeiter/fahrzeuge")
                        .header("Authorization", "Bearer " + VALID_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(wrapper)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Es ist ein Fehler aufgetreten"));
    }

    @Test
    void testDeleteFahrzeuge_Success() throws Exception {
        long fahrzeugId = 123L;

        when(mitarbeiterService.eingetragenesFahrzeugLoeschen(fahrzeugId, VALID_TOKEN)).thenReturn(true);

        mockMvc.perform(delete("/mitarbeiter/fahrzeuge/loeschen")
                        .param("fahrzeugId", String.valueOf(fahrzeugId))
                        .header("Authorization", "Bearer " + VALID_TOKEN))
                .andExpect(status().isOk())
                .andExpect(content().string("Fahrzeug wurde geloescht"));
    }

    @Test
    void testDeleteFahrzeuge_Failure() throws Exception {
        long fahrzeugId = 123L;

        when(mitarbeiterService.eingetragenesFahrzeugLoeschen(fahrzeugId, VALID_TOKEN)).thenReturn(false);

        mockMvc.perform(delete("/mitarbeiter/fahrzeuge/loeschen")
                        .param("fahrzeugId", String.valueOf(fahrzeugId))
                        .header("Authorization", "Bearer " + VALID_TOKEN))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Es ist ein Fehler aufgetreten"));
    }
}
