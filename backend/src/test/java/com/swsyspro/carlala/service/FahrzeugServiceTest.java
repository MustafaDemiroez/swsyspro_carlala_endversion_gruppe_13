package com.swsyspro.carlala.service;

import com.swsyspro.carlala.data.Fahrzeug;
import com.swsyspro.carlala.helper.wrapper.FahrzeugFilterWrapper;
import com.swsyspro.carlala.repository.FahrzeugRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class FahrzeugServiceTest {

    @Mock
    private FahrzeugRepository fahrzeugRepository;

    @InjectMocks
    private FahrzeugService fahrzeugService;

    private Fahrzeug dummyFahrzeug;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        dummyFahrzeug = Fahrzeug.builder()
                .fahrzeugId(1L)
                .marke("BMW")
                .modell("X3")
                .farbe("Schwarz")
                .kilometerStand(50000L)
                .preis(30000L)
                .sitzPlaetze(5)
                .schaeden(false)
                .verfuegbar(true)
                .build();
    }

    @Test
    void testAlleNachVerfuagbarkeitFahrzeuge() {
        when(fahrzeugRepository.findByVerfuegbar(true)).thenReturn(List.of(dummyFahrzeug));

        List<Fahrzeug> result = fahrzeugService.alleNachVerfuagbarkeitFahrzeuge(true);

        assertThat(result).containsExactly(dummyFahrzeug);
        verify(fahrzeugRepository).findByVerfuegbar(true);
    }

    @Test
    void testAlleFahrzeuge() {
        when(fahrzeugRepository.findAll()).thenReturn(List.of(dummyFahrzeug));

        List<Fahrzeug> result = fahrzeugService.alleFahrzeuge();

        assertThat(result).containsExactly(dummyFahrzeug);
        verify(fahrzeugRepository).findAll();
    }

    @Test
    void testFindeFahrzeugeNachFilter() {
        FahrzeugFilterWrapper filter = new FahrzeugFilterWrapper();
        filter.setFarbe("Schwarz");
        filter.setMarke("BMW");
        filter.setModell("X3");
        filter.setKilometerStandWenigerAls(60000L);
        filter.setPreisWenigerAls(35000L);
        filter.setSitzPlaetze(5);
        filter.setSchaeden(false);

        when(fahrzeugRepository.findAll()).thenReturn(List.of(dummyFahrzeug));

        List<Fahrzeug> result = fahrzeugService.findeFahrzeugeNachFilter(filter);

        assertThat(result).containsExactly(dummyFahrzeug);
        verify(fahrzeugRepository).findAll();
    }

    @Test
    void testFindeFahrzeugeNachFilter_KeinTreffer() {
        FahrzeugFilterWrapper filter = new FahrzeugFilterWrapper();
        filter.setFarbe("Weiß");
        filter.setMarke("Audi");
        filter.setModell("A4");
        filter.setKilometerStandWenigerAls(10000L);
        filter.setPreisWenigerAls(20000L);
        filter.setSitzPlaetze(4);
        filter.setSchaeden(true);

        when(fahrzeugRepository.findAll()).thenReturn(List.of(dummyFahrzeug));

        List<Fahrzeug> result = fahrzeugService.findeFahrzeugeNachFilter(filter);

        assertThat(result).isEmpty();
        verify(fahrzeugRepository).findAll();
    }

    @Test
    void testFindeFahrzeugAnhandId_Erfolgreich() {
        when(fahrzeugRepository.findByFahrzeugId(1L)).thenReturn(Optional.of(dummyFahrzeug));

        Fahrzeug result = fahrzeugService.findeFahzeugAnhandId(1L);

        assertThat(result).isEqualTo(dummyFahrzeug);
        verify(fahrzeugRepository).findByFahrzeugId(1L);
    }

    @Test
    void testFindeFahrzeugAnhandId_NichtGefunden() {
        when(fahrzeugRepository.findByFahrzeugId(1L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> fahrzeugService.findeFahzeugAnhandId(1L));

        verify(fahrzeugRepository).findByFahrzeugId(1L);
    }
}
