package com.swsyspro.carlala.service;

import com.swsyspro.carlala.data.Nutzer;
import com.swsyspro.carlala.data.Tarif;
import com.swsyspro.carlala.helper.datentypen.NutzerTyp;
import com.swsyspro.carlala.helper.datentypen.TarifTyp;
import com.swsyspro.carlala.repository.NutzerRepository;
import com.swsyspro.carlala.repository.TarifRepository;
import com.swsyspro.carlala.security.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TarifServiceTest {

    @Mock
    private TarifRepository tarifRepository;

    @Mock
    private NutzerRepository nutzerRepository;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private TarifService tarifService;

    private Tarif dummyTarif;
    private Nutzer dummyNutzer;

    @BeforeEach
    void setUp() {
        dummyTarif = Tarif.builder()
                .tarifId(1L)
                .tarifName("Standard")
                .tarifArt(TarifTyp.BASIC)
                .basisBetrag(100L)
                .studenZuschlag(10L)
                .kilometerZuschlag(5L)
                .build();

        dummyNutzer = Nutzer.builder()
                .nutzerId(1L)
                .email("test@example.com")
                .nutzerArt(NutzerTyp.KUNDE)
                .tarifArt(TarifTyp.BASIC)
                .fuehrerscheinNr("F123")
                .persoNr("P123")
                .telefonNr("015112345678")
                .build();
    }

    @Test
    void testAlleTarife_ReturnsListOfTarife() {
        when(tarifRepository.findAll()).thenReturn(Arrays.asList(dummyTarif));

        List<Tarif> result = tarifService.alleTarife();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTarifName()).isEqualTo("Standard");
    }

    @Test
    void testWechselTarif_ValidNutzerId_ReturnsTrue() {
        when(nutzerRepository.findById(1L)).thenReturn(Optional.of(dummyNutzer));

        boolean result = tarifService.wechselTarif(1L, TarifTyp.PREMIUM);

        assertThat(result).isTrue();
        verify(nutzerRepository).save(any(Nutzer.class));
    }

    @Test
    void testWechselTarif_InvalidNutzerId_ThrowsException() {
        when(nutzerRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> tarifService.wechselTarif(999L, TarifTyp.PREMIUM))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Nutzer existiert nicht");
    }

    @Test
    void testLoescheTarif_WithValidMitarbeiterToken_ReturnsTrue() {
        when(tarifRepository.findByTarifArt(TarifTyp.BASIC)).thenReturn(Optional.of(dummyTarif));
        when(jwtUtil.extractUserNutzerArt("validToken")).thenReturn("MITARBEITER");

        boolean result = tarifService.loescheTarif(TarifTyp.BASIC, "validToken");

        assertThat(result).isTrue();
        verify(tarifRepository).delete(dummyTarif);
    }

    @Test
    void testLoescheTarif_TarifNotFound_ThrowsException() {
        when(tarifRepository.findByTarifArt(TarifTyp.BASIC)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> tarifService.loescheTarif(TarifTyp.BASIC, "token"))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Tarif wurde nicht gefunden");
    }

    @Test
    void testLoescheTarif_NotAuthorized_ThrowsException() {
        when(tarifRepository.findByTarifArt(TarifTyp.BASIC)).thenReturn(Optional.of(dummyTarif));
        when(jwtUtil.extractUserNutzerArt("invalidToken")).thenReturn("KUNDE");

        assertThatThrownBy(() -> tarifService.loescheTarif(TarifTyp.BASIC, "invalidToken"))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Sie sind nicht dazu berechtigt Tarife zu loeschen");
    }
}
