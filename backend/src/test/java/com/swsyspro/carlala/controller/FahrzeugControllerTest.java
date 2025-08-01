package com.swsyspro.carlala.controller;

import com.swsyspro.carlala.data.Fahrzeug;
import com.swsyspro.carlala.helper.wrapper.FahrzeugFilterWrapper;
import com.swsyspro.carlala.service.FahrzeugService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class FahrzeugControllerTest {

    @Mock
    private FahrzeugService fahrzeugService;

    @InjectMocks
    private FahrzeugController fahrzeugController;

    private Fahrzeug fahrzeug1;
    private Fahrzeug fahrzeug2;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        fahrzeug1 = Fahrzeug.builder()
                .fahrzeugId(1L)
                .marke("MarkeA")
                .modell("ModellA")
                .preis(10000L)
                .verfuegbar(true)
                .sitzPlaetze(4)
                .kilometerStand(50000)
                .farbe("Rot")
                .schaeden(false)
                .bildPfad("pfad1.jpg")
                .build();

        fahrzeug2 = Fahrzeug.builder()
                .fahrzeugId(2L)
                .marke("MarkeB")
                .modell("ModellB")
                .preis(15000L)
                .verfuegbar(true)
                .sitzPlaetze(5)
                .kilometerStand(30000)
                .farbe("Blau")
                .schaeden(false)
                .bildPfad("pfad2.jpg")
                .build();
    }

    @Test
    void getAllFahrzeuge_ReturnsListOfFahrzeuge() {
        List<Fahrzeug> fahrzeuge = Arrays.asList(fahrzeug1, fahrzeug2);
        when(fahrzeugService.alleFahrzeuge()).thenReturn(fahrzeuge);

        ResponseEntity<List<Fahrzeug>> response = fahrzeugController.getAllFahrzeuge();

        assertThat(response.getStatusCodeValue()).isEqualTo(200);
        assertThat(response.getBody()).hasSize(2);
        verify(fahrzeugService, times(1)).alleFahrzeuge();
    }

    @Test
    void getFahrzeugById_ReturnsFahrzeug() {
        when(fahrzeugService.findeFahzeugAnhandId(1L)).thenReturn(fahrzeug1);

        ResponseEntity<Fahrzeug> response = fahrzeugController.getFahrzeugById(1L);

        assertThat(response.getStatusCodeValue()).isEqualTo(200);
        assertThat(response.getBody().getFahrzeugId()).isEqualTo(1L);
        verify(fahrzeugService, times(1)).findeFahzeugAnhandId(1L);
    }

    @Test
    void getFilterPage_ReturnsConfirmationString() {
        ResponseEntity<String> response = fahrzeugController.getFilterPage();

        assertThat(response.getStatusCodeValue()).isEqualTo(200);
        assertThat(response.getBody()).isEqualTo("Hier können sie Fahrzeuge filtern:");
    }

    @Test
    void postFilterFahrzeuge_ReturnsFilteredFahrzeuge() {
        FahrzeugFilterWrapper filterWrapper = new FahrzeugFilterWrapper();
        List<Fahrzeug> gefilterteFahrzeuge = Arrays.asList(fahrzeug2);
        when(fahrzeugService.findeFahrzeugeNachFilter(ArgumentMatchers.any(FahrzeugFilterWrapper.class)))
                .thenReturn(gefilterteFahrzeuge);

        ResponseEntity<List<Fahrzeug>> response = fahrzeugController.postFilterFahrzeuge(filterWrapper);

        assertThat(response.getStatusCodeValue()).isEqualTo(200);
        assertThat(response.getBody()).hasSize(1);
        assertThat(response.getBody().get(0).getFahrzeugId()).isEqualTo(2L);
        verify(fahrzeugService, times(1)).findeFahrzeugeNachFilter(filterWrapper);
    }
}
