package com.swsyspro.carlala.service;

import com.swsyspro.carlala.data.Fahrzeug;
import com.swsyspro.carlala.data.Tarif;
import com.swsyspro.carlala.helper.datentypen.NutzerTyp;
import com.swsyspro.carlala.helper.datentypen.TarifTyp;
import com.swsyspro.carlala.helper.wrapper.FahrzeugEintragWrapper;
import com.swsyspro.carlala.repository.FahrzeugRepository;
import com.swsyspro.carlala.repository.TarifRepository;
import com.swsyspro.carlala.security.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MitarbeiterServiceTest {

    @InjectMocks
    private MitarbeiterService mitarbeiterService;

    @Mock
    private FahrzeugRepository fahrzeugRepository;

    @Mock
    private TarifRepository tarifRepository;

    @Mock
    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    private static final String MITARBEITER_TOKEN = "valid_token";
    private static final String KUNDE_TOKEN = "invalid_token";

    @Test
    void testNeuesFahrzeugEintragen_Success() {
        FahrzeugEintragWrapper wrapper = new FahrzeugEintragWrapper();
        wrapper.setKilometerStand(1000);
        wrapper.setFarbe("Rot");
        wrapper.setMarke("VW");
        wrapper.setModell("Golf");
        wrapper.setSitzPlaetze(5);
        wrapper.setSchaeden(false);
        wrapper.setVerfuegbar(true);
        wrapper.setPreis((long) 99.99);
        wrapper.setBildpfad("pfad/zum/bild.jpg");

        when(jwtUtil.extractUserNutzerArt(MITARBEITER_TOKEN)).thenReturn(NutzerTyp.MITARBEITER.name());

        boolean result = mitarbeiterService.neuesFahrzeugEintragen(wrapper, MITARBEITER_TOKEN);

        assertTrue(result);
        verify(fahrzeugRepository, times(1)).save(any(Fahrzeug.class));
    }

    @Test
    void testNeuesFahrzeugEintragen_Unauthorized() {
        FahrzeugEintragWrapper wrapper = new FahrzeugEintragWrapper();
        when(jwtUtil.extractUserNutzerArt(KUNDE_TOKEN)).thenReturn(NutzerTyp.KUNDE.name());

        RuntimeException exception = assertThrows(RuntimeException.class, () ->
                mitarbeiterService.neuesFahrzeugEintragen(wrapper, KUNDE_TOKEN));

        assertEquals("Sie besitzen keine Rechte um Tarife zu erstellen", exception.getMessage());
        verify(fahrzeugRepository, never()).save(any());
    }

    @Test
    void testEingetragenesFahrzeugLoeschen_Success() {
        long fahrzeugId = 1L;
        Fahrzeug fahrzeug = new Fahrzeug();

        when(jwtUtil.extractUserNutzerArt(MITARBEITER_TOKEN)).thenReturn(NutzerTyp.MITARBEITER.name());
        when(fahrzeugRepository.findByFahrzeugId(fahrzeugId)).thenReturn(Optional.of(fahrzeug));

        boolean result = mitarbeiterService.eingetragenesFahrzeugLoeschen(fahrzeugId, MITARBEITER_TOKEN);

        assertTrue(result);
        verify(fahrzeugRepository).delete(fahrzeug);
    }

    @Test
    void testEingetragenesFahrzeugLoeschen_NotFound() {
        long fahrzeugId = 1L;

        when(fahrzeugRepository.findByFahrzeugId(fahrzeugId)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () ->
                mitarbeiterService.eingetragenesFahrzeugLoeschen(fahrzeugId, MITARBEITER_TOKEN));

        assertEquals("Fahrzeug konnt anhand Id nicht gefunden werden", exception.getMessage());
    }

    @Test
    void testEingetragenesFahrzeugLoeschen_Unauthorized() {
        long fahrzeugId = 1L;
        Fahrzeug fahrzeug = new Fahrzeug();

        when(jwtUtil.extractUserNutzerArt(KUNDE_TOKEN)).thenReturn(NutzerTyp.KUNDE.name());
        when(fahrzeugRepository.findByFahrzeugId(fahrzeugId)).thenReturn(Optional.of(fahrzeug));

        RuntimeException exception = assertThrows(RuntimeException.class, () ->
                mitarbeiterService.eingetragenesFahrzeugLoeschen(fahrzeugId, KUNDE_TOKEN));

        assertEquals("Sie besitzen keine Rechte um Fahrzeuge zu loeschen", exception.getMessage());
    }

    @Test
    void testNeuenTarifErstellen_Success() {
        Tarif tarif = new Tarif();
        tarif.setTarifArt(TarifTyp.BASIC);

        when(jwtUtil.extractUserNutzerArt(MITARBEITER_TOKEN)).thenReturn(NutzerTyp.MITARBEITER.name());
        when(tarifRepository.findByTarifArt(tarif.getTarifArt())).thenReturn(Optional.empty());

        boolean result = mitarbeiterService.neuenTarifErstellen(tarif, MITARBEITER_TOKEN);

        assertTrue(result);
        verify(tarifRepository).save(tarif);
    }

    @Test
    void testNeuenTarifErstellen_TarifExistiert() {
        Tarif tarif = new Tarif();
        tarif.setTarifArt(TarifTyp.BASIC);

        when(tarifRepository.findByTarifArt(tarif.getTarifArt())).thenReturn(Optional.of(tarif));

        RuntimeException exception = assertThrows(RuntimeException.class, () ->
                mitarbeiterService.neuenTarifErstellen(tarif, MITARBEITER_TOKEN));

        assertEquals("Es gibt bereits diese Tarifart!", exception.getMessage());
    }

    @Test
    void testNeuenTarifErstellen_Unauthorized() {
        Tarif tarif = new Tarif();
        tarif.setTarifArt(TarifTyp.BASIC);

        when(tarifRepository.findByTarifArt(tarif.getTarifArt())).thenReturn(Optional.empty());
        when(jwtUtil.extractUserNutzerArt(KUNDE_TOKEN)).thenReturn(NutzerTyp.KUNDE.name());

        RuntimeException exception = assertThrows(RuntimeException.class, () ->
                mitarbeiterService.neuenTarifErstellen(tarif, KUNDE_TOKEN));

        assertEquals("Sie besitzen keine Rechte um Tarife zu erstellen", exception.getMessage());
    }
}
