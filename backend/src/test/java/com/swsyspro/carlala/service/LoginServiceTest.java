package com.swsyspro.carlala.service;

import com.swsyspro.carlala.data.Nutzer;
import com.swsyspro.carlala.helper.datentypen.NutzerTyp;
import com.swsyspro.carlala.repository.NutzerRepository;
import com.swsyspro.carlala.security.JwtUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LoginServiceTest {

    @Mock
    private NutzerRepository nutzerRepository;

    @Mock
    private BCryptPasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private LoginService loginService;

    @Test
    void testLogin_erfolgreich() {
        // Arrange
        String email = "ben@example.com";
        String rawPassword = "passwort123";
        String hashedPassword = "$2a$10$mockedHash";
        String expectedToken = "mocked.jwt.token";

        Nutzer mockNutzer = new Nutzer();
        mockNutzer.setNutzerId(1L);
        mockNutzer.setVorname("Ben");
        mockNutzer.setNachname("Talking");
        mockNutzer.setEmail(email);
        mockNutzer.setNutzerPasswort(hashedPassword);
        mockNutzer.setNutzerArt(NutzerTyp.KUNDE);

        when(nutzerRepository.findByEmail(email)).thenReturn(Optional.of(mockNutzer));
        when(passwordEncoder.matches(rawPassword, hashedPassword)).thenReturn(true);
        when(jwtUtil.generateToken(mockNutzer)).thenReturn(expectedToken);

        // Act
        String token = loginService.nutzerAnmelden(email, rawPassword);

        // Assert
        assertThat(token).isEqualTo(expectedToken);
        verify(nutzerRepository).findByEmail(email);
        verify(passwordEncoder).matches(rawPassword, hashedPassword);
        verify(jwtUtil).generateToken(mockNutzer);
    }

    @Test
    void testLogin_nutzerNichtGefunden() {
        // Arrange
        String email = "nicht@da.de";
        when(nutzerRepository.findByEmail(email)).thenReturn(Optional.empty());

        // Act + Assert
        assertThatThrownBy(() -> loginService.nutzerAnmelden(email, "egal"))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Es gibt keinen Nutzer mit dieser E-Mail!");

        verify(nutzerRepository).findByEmail(email);
        verifyNoInteractions(passwordEncoder, jwtUtil);
    }

    @Test
    void testLogin_falschesPasswort() {
        // Arrange
        String email = "ben@example.com";
        String falschesPasswort = "falsch";
        String korrektesHash = "$2a$10$hashedpassword";

        Nutzer nutzer = new Nutzer();
        nutzer.setEmail(email);
        nutzer.setNutzerPasswort(korrektesHash);

        when(nutzerRepository.findByEmail(email)).thenReturn(Optional.of(nutzer));
        when(passwordEncoder.matches(falschesPasswort, korrektesHash)).thenReturn(false);

        // Act + Assert
        assertThatThrownBy(() -> loginService.nutzerAnmelden(email, falschesPasswort))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Sie haben ein falsches Passwort eingegeben!");

        verify(passwordEncoder).matches(falschesPasswort, korrektesHash);
        verify(jwtUtil, never()).generateToken(any());
    }
}
