package com.swsyspro.carlala.service;

import com.swsyspro.carlala.data.Nutzer;
import com.swsyspro.carlala.helper.datentypen.NutzerTyp;
import com.swsyspro.carlala.helper.wrapper.NutzerLoeschenWrapper;
import com.swsyspro.carlala.helper.wrapper.NutzerUpdateWrapper;
import com.swsyspro.carlala.repository.NutzerRepository;
import com.swsyspro.carlala.security.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NutzerServiceTest {

    @Mock private NutzerRepository nutzerRepository;
    @Mock private JwtUtil jwtUtil;
    @Mock private BCryptPasswordEncoder bCryptPasswordEncoder;
    @Mock private ModelMapper modelMapper;

    @InjectMocks private NutzerService nutzerService;

    private Nutzer dummyNutzer;

    @BeforeEach
    void setup() {
        dummyNutzer = new Nutzer();
        dummyNutzer.setNutzerId(1L);
        dummyNutzer.setVorname("Test");
        dummyNutzer.setNachname("User");
        dummyNutzer.setEmail("test@example.com");
        dummyNutzer.setTelefonNr("123456");
        dummyNutzer.setPersoNr("P1234");
        dummyNutzer.setFuehrerscheinNr("F1234");
        dummyNutzer.setNutzerPasswort("hashedPw");
        dummyNutzer.setNutzerArt(NutzerTyp.KUNDE);
    }

    @Test
    void test_alleNutzer_adminRolle() {
        when(jwtUtil.extractUserNutzerArt("admin-token")).thenReturn(NutzerTyp.ADMIN.name());
        when(nutzerRepository.findAll()).thenReturn(List.of(dummyNutzer));

        List<Nutzer> result = nutzerService.alleNutzer("admin-token");

        assertThat(result).containsExactly(dummyNutzer);
    }

    @Test
    void test_alleNutzer_keinZugriff() {
        when(jwtUtil.extractUserNutzerArt("kunde-token")).thenReturn(NutzerTyp.KUNDE.name());

        List<Nutzer> result = nutzerService.alleNutzer("kunde-token");

        assertThat(result).isNull();
    }

    @Test
    void test_gebeNutzerProfil_erfolgreich() {
        when(nutzerRepository.findById(1L)).thenReturn(Optional.of(dummyNutzer));

        Nutzer result = nutzerService.gebeNutzerProfil(1L);

        assertThat(result).isEqualTo(dummyNutzer);
    }

    @Test
    void test_gebeNutzerProfil_nichtGefunden() {
        when(nutzerRepository.findById(2L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> nutzerService.gebeNutzerProfil(2L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Profil");
    }

    @Test
    void test_neueNutzer_erfolgreich() {
        when(nutzerRepository.findByTelefonNr(any())).thenReturn(Optional.empty());
        when(nutzerRepository.findByPersoNr(any())).thenReturn(Optional.empty());
        when(nutzerRepository.findByFuehrerscheinNr(any())).thenReturn(Optional.empty());

        boolean result = nutzerService.neueNutzer(dummyNutzer);

        assertThat(result).isTrue();
        verify(nutzerRepository).save(dummyNutzer);
    }

    @Test
    void test_neueNutzer_doppeltRegistriert() {
        when(nutzerRepository.findByTelefonNr(any())).thenReturn(Optional.of(dummyNutzer));
        when(nutzerRepository.findByPersoNr(any())).thenReturn(Optional.empty());
        when(nutzerRepository.findByFuehrerscheinNr(any())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> nutzerService.neueNutzer(dummyNutzer))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("E-Mail");
    }

    @Test
    void test_updateNutzer_mitPasswort() {
        NutzerUpdateWrapper wrapper = new NutzerUpdateWrapper();
        wrapper.setPasswortAlt("alt");
        wrapper.setNutzerPasswort("neu");

        when(nutzerRepository.findById(1L)).thenReturn(Optional.of(dummyNutzer));
        when(bCryptPasswordEncoder.matches("alt", "hashedPw")).thenReturn(true);
        when(bCryptPasswordEncoder.encode("neu")).thenReturn("hashedNeu");

        boolean result = nutzerService.updateNutzer(wrapper, 1L);

        assertThat(result).isTrue();
        verify(modelMapper).map(wrapper, dummyNutzer);
        verify(nutzerRepository).save(dummyNutzer);
    }

    @Test
    void test_updateNutzer_falschesAltesPasswort() {
        NutzerUpdateWrapper wrapper = new NutzerUpdateWrapper();
        wrapper.setPasswortAlt("falsch");

        when(nutzerRepository.findById(1L)).thenReturn(Optional.of(dummyNutzer));
        when(bCryptPasswordEncoder.matches("falsch", "hashedPw")).thenReturn(false);

        assertThatThrownBy(() -> nutzerService.updateNutzer(wrapper, 1L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Passwort");
    }

    @Test
    void test_loescheEigenenNutzer_erfolgreich() {
        NutzerLoeschenWrapper wrapper = new NutzerLoeschenWrapper();
        wrapper.setPasswort("secret");

        when(jwtUtil.extractUserNutzerId("token")).thenReturn(Math.toIntExact(1L));
        when(nutzerRepository.findById(1L)).thenReturn(Optional.of(dummyNutzer));
        when(bCryptPasswordEncoder.matches("secret", "hashedPw")).thenReturn(true);

        boolean result = nutzerService.loescheEigenenNutzer(wrapper, "token");

        assertThat(result).isTrue();
        verify(nutzerRepository).delete(dummyNutzer);
    }

    @Test
    void test_loescheEigenenNutzer_falschesPasswort() {
        NutzerLoeschenWrapper wrapper = new NutzerLoeschenWrapper();
        wrapper.setPasswort("wrong");

        when(jwtUtil.extractUserNutzerId("token")).thenReturn(Math.toIntExact(1L));
        when(nutzerRepository.findById(1L)).thenReturn(Optional.of(dummyNutzer));
        when(bCryptPasswordEncoder.matches("wrong", "hashedPw")).thenReturn(false);

        assertThatThrownBy(() -> nutzerService.loescheEigenenNutzer(wrapper, "token"))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Passwort");
    }
}
