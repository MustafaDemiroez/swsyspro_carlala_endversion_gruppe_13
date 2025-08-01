package com.swsyspro.carlala.controller;

import com.swsyspro.carlala.config.NoSecurityConfig;
import com.swsyspro.carlala.data.Nutzer;
import com.swsyspro.carlala.helper.datentypen.NutzerTyp;
import com.swsyspro.carlala.security.JwtUtil;
import com.swsyspro.carlala.service.MitarbeiterService;
import com.swsyspro.carlala.service.NutzerService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AdminController.class)
@Import(NoSecurityConfig.class)
@ActiveProfiles("TestConfig")
class AdminControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private MitarbeiterService mitarbeiterService;

    @MockBean
    private NutzerService nutzerService;

    @MockBean
    private JwtUtil jwtUtil;

    // Gültige JWT-Struktur (zwei Punkte), aber der Inhalt wird nicht geparst dank Mocking
    private static final String VALID_ADMIN_TOKEN = "header.payload.signature";
    private static final String VALID_USER_TOKEN = "user.header.payload";

    @Test
    void testGetAdminPage_WithValidAdminToken_ShouldReturnAdminPage() throws Exception {
        when(jwtUtil.extractUserNutzerArt(VALID_ADMIN_TOKEN)).thenReturn(NutzerTyp.ADMIN.name());

        mockMvc.perform(get("/admin")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + VALID_ADMIN_TOKEN))
                .andExpect(status().isOk())
                .andExpect(content().string("Hier befindet sich die Admin-Seite"));
    }

    @Test
    void testGetAdminPage_WithInvalidToken_ShouldReturnUnauthorized() throws Exception {
        when(jwtUtil.extractUserNutzerArt(VALID_USER_TOKEN)).thenReturn(NutzerTyp.KUNDE.name());

        mockMvc.perform(get("/admin")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + VALID_USER_TOKEN))
                .andExpect(status().isUnauthorized())
                .andExpect(content().string("Sie dürfen auf diese Seite nicht zugreifen"));
    }

    @Test
    void testGetAdminNutzerPage_ShouldReturnAllNutzer() throws Exception {
        when(jwtUtil.extractUserNutzerArt(VALID_ADMIN_TOKEN)).thenReturn(NutzerTyp.ADMIN.name());

        List<Nutzer> dummyNutzerList = Arrays.asList(new Nutzer(), new Nutzer());
        when(nutzerService.alleNutzer(VALID_ADMIN_TOKEN)).thenReturn(dummyNutzerList);

        mockMvc.perform(get("/admin/nutzer")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + VALID_ADMIN_TOKEN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(dummyNutzerList.size()));
    }
}
