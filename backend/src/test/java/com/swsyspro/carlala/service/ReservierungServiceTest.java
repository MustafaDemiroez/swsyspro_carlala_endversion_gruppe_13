package com.swsyspro.carlala.service;

import com.swsyspro.carlala.data.Fahrzeug;
import com.swsyspro.carlala.data.Nutzer;
import com.swsyspro.carlala.data.Reservierung;
import com.swsyspro.carlala.helper.datentypen.StandtortTyp;
import com.swsyspro.carlala.helper.wrapper.ReservierungUpdateWrapper;
import com.swsyspro.carlala.helper.wrapper.ReservierungsDatenWrapper;
import com.swsyspro.carlala.repository.FahrzeugRepository;
import com.swsyspro.carlala.repository.NutzerRepository;
import com.swsyspro.carlala.repository.ReservierungRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.modelmapper.ModelMapper;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ReservierungServiceTest {

    @Mock
    private NutzerRepository nutzerRepository;

    @Mock
    private ReservierungRepository reservierungRepository;

    @Mock
    private FahrzeugRepository fahrzeugRepository;

    @Mock
    private ModelMapper modelMapper;

    @InjectMocks
    private ReservierungService reservierungService;

    private Nutzer dummyNutzer;
    private Fahrzeug dummyFahrzeug;
    private Reservierung dummyReservierung;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        dummyNutzer = Nutzer.builder()
                .nutzerId(1L)
                .email("test@example.com")
                .build();

        dummyFahrzeug = Fahrzeug.builder()
                .fahrzeugId(1L)
                .build();

        dummyReservierung = Reservierung.builder()
                .reservierungId(1L)
                .nutzer(dummyNutzer)
                .fahrzeug(dummyFahrzeug)
                .startZeit(System.currentTimeMillis())
                .endZeit(System.currentTimeMillis() + 3600000)
                .abholOrt(StandtortTyp.BERLIN)
                .abgabeOrt(StandtortTyp.BREMEN)
                .build();
    }

    @Test
    void testAlleReservierungVonNutzer_Erfolgreich() {
        when(nutzerRepository.findById(1L)).thenReturn(Optional.of(dummyNutzer));
        when(reservierungRepository.findByNutzer(dummyNutzer)).thenReturn(List.of(dummyReservierung));

        List<Reservierung> result = reservierungService.allerReservierungVonNutzer(1L);

        assertThat(result).isNotNull();
        assertThat(result).hasSize(1);
        verify(nutzerRepository).findById(1L);
        verify(reservierungRepository).findByNutzer(dummyNutzer);
    }

    @Test
    void testAlleReservierungVonNutzer_NutzerNichtGefunden() {
        when(nutzerRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> reservierungService.allerReservierungVonNutzer(1L));
        verify(nutzerRepository).findById(1L);
        verifyNoInteractions(reservierungRepository);
    }

    @Test
    void testNeueReservierung_Erfolg() {
        ReservierungsDatenWrapper daten = new ReservierungsDatenWrapper();
        daten.setStartZeit(System.currentTimeMillis());
        daten.setEndZeit(System.currentTimeMillis() + 3600000);
        daten.setAbholOrt(StandtortTyp.BERLIN);
        daten.setAbgabeOrt(StandtortTyp.HANNOVER);

        when(nutzerRepository.findById(1L)).thenReturn(Optional.of(dummyNutzer));
        when(fahrzeugRepository.findByFahrzeugIdAndVerfuegbar(1L, true)).thenReturn(Optional.of(dummyFahrzeug));
        when(reservierungRepository.save(any(Reservierung.class))).thenAnswer(invocation -> invocation.getArgument(0));

        boolean result = reservierungService.neueReservierung(daten, 1L, 1L);

        assertThat(result).isTrue();
        verify(reservierungRepository, times(1)).save(any(Reservierung.class));
    }

    @Test
    void testNeueReservierung_FahrzeugUndNutzerNichtGefunden() {
        when(nutzerRepository.findById(1L)).thenReturn(Optional.empty());
        when(fahrzeugRepository.findByFahrzeugIdAndVerfuegbar(1L, true)).thenReturn(Optional.empty());

        boolean result = reservierungService.neueReservierung(new ReservierungsDatenWrapper(), 1L, 1L);

        assertThat(result).isFalse();
        verify(reservierungRepository, never()).save(any());
    }

    @Test
    void testUpdateReservierung_Erfolgreich() {
        // Setup: Dummy Reservierung im Repository vorhanden
        ReservierungsDatenWrapper daten = new ReservierungsDatenWrapper();
        daten.setStartZeit(1721184000000L);  // Beispiel: 17.07.2024 00:00
        daten.setEndZeit(1721187600000L);    // +1 Stunde
        daten.setAbholOrt(StandtortTyp.BERLIN);
        daten.setAbgabeOrt(StandtortTyp.BREMEN);

        ReservierungUpdateWrapper updateWrapper = new ReservierungUpdateWrapper();
        updateWrapper.setReservierungId(1L);
        updateWrapper.setReservierungsDaten(daten);

        when(reservierungRepository.findByReservierungId(1L)).thenReturn(Optional.of(dummyReservierung));

        // Simulation des manuellen Mappings (falls nicht mit MapStruct etc.)
        doAnswer(invocation -> {
            ReservierungsDatenWrapper src = updateWrapper.getReservierungsDaten();
            dummyReservierung.setStartZeit(src.getStartZeit());
            dummyReservierung.setEndZeit(src.getEndZeit());
            dummyReservierung.setAbholOrt(src.getAbholOrt());
            dummyReservierung.setAbgabeOrt(src.getAbgabeOrt());
            return null;
        }).when(modelMapper).map(any(ReservierungUpdateWrapper.class), eq(dummyReservierung));

        when(reservierungRepository.save(dummyReservierung)).thenReturn(dummyReservierung);

        // Act
        boolean result = reservierungService.updateReservierung(updateWrapper);

        // Assert
        assertThat(result).isTrue();
        assertThat(dummyReservierung.getStartZeit()).isEqualTo(daten.getStartZeit());
        assertThat(dummyReservierung.getAbholOrt()).isEqualTo(StandtortTyp.BERLIN);
        assertThat(dummyReservierung.getAbgabeOrt()).isEqualTo(StandtortTyp.BREMEN);
    }

    @Test
    void testUpdateReservierung_ReservierungNichtGefunden() {
        ReservierungUpdateWrapper updateWrapper = new ReservierungUpdateWrapper();
        updateWrapper.setReservierungId(1L);

        when(reservierungRepository.findByReservierungId(1L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> reservierungService.updateReservierung(updateWrapper));

        verify(reservierungRepository).findByReservierungId(1L);
        verifyNoMoreInteractions(modelMapper);
    }

    @Test
    void testLoescheReservierung_Erfolgreich() {
        when(reservierungRepository.findByReservierungId(1L)).thenReturn(Optional.of(dummyReservierung));

        boolean result = reservierungService.loescheReservierung(1L);

        assertThat(result).isTrue();
        verify(reservierungRepository).findByReservierungId(1L);
        verify(reservierungRepository).delete(dummyReservierung);
    }

    @Test
    void testLoescheReservierung_ReservierungNichtGefunden() {
        when(reservierungRepository.findByReservierungId(1L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> reservierungService.loescheReservierung(1L));

        verify(reservierungRepository).findByReservierungId(1L);
        verify(reservierungRepository, never()).delete(any());
    }
}
