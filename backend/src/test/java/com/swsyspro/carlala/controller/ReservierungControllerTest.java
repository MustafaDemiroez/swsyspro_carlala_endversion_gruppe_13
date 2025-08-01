package com.swsyspro.carlala.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.swsyspro.carlala.config.NoSecurityConfig;
import com.swsyspro.carlala.data.Reservierung;
import com.swsyspro.carlala.helper.datentypen.StandtortTyp;
import com.swsyspro.carlala.helper.wrapper.NeueReservierungWrapper;
import com.swsyspro.carlala.helper.wrapper.ReservierungUpdateWrapper;
import com.swsyspro.carlala.helper.wrapper.ReservierungsDatenWrapper;
import com.swsyspro.carlala.security.JwtUtil;
import com.swsyspro.carlala.service.ReservierungService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ReservierungController.class)
@Import(NoSecurityConfig.class)
@ActiveProfiles("TestConfig")
public class ReservierungControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ReservierungService reservierungService;

    @MockBean
    private JwtUtil jwtUtil;

    private static final String TOKEN = "Bearer dummy_token";
    private static final long NUTZER_ID = 1L;
    private static final long FAHRZEUG_ID = 2L;

    @Test
    void testGetNeueReservierung() throws Exception {
        mockMvc.perform(get("/reservierung/erstellen"))
                .andExpect(status().isOk())
                .andExpect(content().string("Neue Reservierung erstellen"));
    }

    @Test
    void testPostNeueReservierung_Success() throws Exception {
        NeueReservierungWrapper wrapper = new NeueReservierungWrapper();
        ReservierungsDatenWrapper daten = new ReservierungsDatenWrapper();
        daten.setStartZeit(123456789L);
        daten.setEndZeit(123456999L);
        daten.setAbholOrt(StandtortTyp.BERLIN);
        daten.setAbgabeOrt(StandtortTyp.BERLIN);
        wrapper.setReservierungsDaten(daten);
        wrapper.setFahrzeugId(FAHRZEUG_ID);

        when(jwtUtil.extractUserNutzerId(anyString())).thenReturn((int) NUTZER_ID);
        when(reservierungService.neueReservierung(any(), eq(NUTZER_ID), eq(FAHRZEUG_ID)))
                .thenReturn(true);

        mockMvc.perform(post("/reservierung/erstellen")
                        .header("Authorization", TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(wrapper)))
                .andExpect(status().isOk())
                .andExpect(content().string("Reservierung wurde erstellt"));
    }

    @Test
    void testPostNeueReservierung_Failure() throws Exception {
        NeueReservierungWrapper wrapper = new NeueReservierungWrapper();
        ReservierungsDatenWrapper daten = new ReservierungsDatenWrapper();
        daten.setStartZeit(0);
        daten.setEndZeit(0);
        daten.setAbholOrt(StandtortTyp.BREMEN);
        daten.setAbgabeOrt(StandtortTyp.BERLIN);
        wrapper.setReservierungsDaten(daten);
        wrapper.setFahrzeugId(FAHRZEUG_ID);

        when(jwtUtil.extractUserNutzerId(anyString())).thenReturn((int) NUTZER_ID);
        when(reservierungService.neueReservierung(any(), eq(NUTZER_ID), eq(FAHRZEUG_ID)))
                .thenReturn(false);

        mockMvc.perform(post("/reservierung/erstellen")
                        .header("Authorization", TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(wrapper)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Es ist ein Fehler aufgetreten"));
    }

    @Test
    void testPostReservierungAendern_Success() throws Exception {
        ReservierungUpdateWrapper wrapper = new ReservierungUpdateWrapper();
        ReservierungsDatenWrapper daten = new ReservierungsDatenWrapper();
        daten.setStartZeit(111L);
        daten.setEndZeit(222L);
        daten.setAbholOrt(StandtortTyp.BERLIN);
        daten.setAbgabeOrt(StandtortTyp.HANNOVER);
        wrapper.setReservierungsDaten(daten);
        wrapper.setReservierungId(10L);

        when(reservierungService.updateReservierung(any())).thenReturn(true);

        mockMvc.perform(post("/reservierung/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(wrapper)))
                .andExpect(status().isOk())
                .andExpect(content().string("Die gewuenschte Reservierung wurde erneuert!"));
    }

    @Test
    void testPostReservierungAendern_Failure() throws Exception {
        ReservierungUpdateWrapper wrapper = new ReservierungUpdateWrapper();
        ReservierungsDatenWrapper daten = new ReservierungsDatenWrapper();
        daten.setStartZeit(111L);
        daten.setEndZeit(222L);
        daten.setAbholOrt(StandtortTyp.BERLIN);
        daten.setAbgabeOrt(StandtortTyp.BREMEN);
        wrapper.setReservierungsDaten(daten);
        wrapper.setReservierungId(99L);

        when(reservierungService.updateReservierung(any())).thenReturn(false);

        mockMvc.perform(post("/reservierung/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(wrapper)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Es ist ein Fehler aufgetreten"));
    }

    @Test
    void testGetNutzerReservierung() throws Exception {
        Reservierung reservierung = new Reservierung();
        when(jwtUtil.extractUserNutzerId(anyString())).thenReturn((int) NUTZER_ID);
        when(reservierungService.allerReservierungVonNutzer(NUTZER_ID)).thenReturn(List.of(reservierung));

        mockMvc.perform(get("/reservierung")
                        .header("Authorization", TOKEN))
                .andExpect(status().isOk());
    }

    @Test
    void testPostLoescheReservierung_Erfolg() throws Exception {
        long reservierungId = 42L;
        when(reservierungService.loescheReservierung(reservierungId)).thenReturn(true);

        mockMvc.perform(delete("/reservierung/loeschen")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reservierungId)))
                .andExpect(status().isOk())
                .andExpect(content().string("Reservierung wurde gelöscht"));
    }

    @Test
    void testPostLoescheReservierung_Fehler() throws Exception {
        long reservierungId = 999L;
        when(reservierungService.loescheReservierung(reservierungId)).thenReturn(false);

        mockMvc.perform(delete("/reservierung/loeschen")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reservierungId)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Es ist ein Fehler aufgetreten"));
    }
}
