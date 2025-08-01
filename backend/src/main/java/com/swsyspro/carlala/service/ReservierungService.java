package com.swsyspro.carlala.service;

import com.swsyspro.carlala.data.Fahrzeug;
import com.swsyspro.carlala.data.Nutzer;
import com.swsyspro.carlala.data.Reservierung;
import com.swsyspro.carlala.helper.wrapper.ReservierungUpdateWrapper;
import com.swsyspro.carlala.repository.FahrzeugRepository;
import com.swsyspro.carlala.repository.NutzerRepository;
import com.swsyspro.carlala.repository.ReservierungRepository;
import com.swsyspro.carlala.helper.wrapper.ReservierungsDatenWrapper;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
public class ReservierungService
{
    @Autowired
    private NutzerRepository nutzerRepository;
    @Autowired
    private ReservierungRepository reservierungRepository;
    @Autowired
    private FahrzeugRepository fahrzeugRepository;
    @Autowired
    private ModelMapper modelMapper;

    public List<Reservierung> allerReservierungVonNutzer(long nutzerId) {
        Optional<Nutzer> result = nutzerRepository.findById(nutzerId);
        if (result.isEmpty()) {
            throw  new RuntimeException();
        }
        Nutzer nutzer = (Nutzer) result.get();
        return reservierungRepository.findByNutzer(nutzer);

    }


    public Boolean neueReservierung(ReservierungsDatenWrapper reservierungsDatenDTO, long nutzerId, long fahrzeugId){
        log.info("ReservierungService::neueReservierung");
        Optional<Fahrzeug> fahrzeugOpt = fahrzeugRepository.findByFahrzeugIdAndVerfuegbar(fahrzeugId, true);
        Optional<Nutzer> nutzerOpt = nutzerRepository.findById(nutzerId);

        if (fahrzeugOpt.isEmpty() && nutzerOpt.isEmpty()){
            log.info("ReservierungService::neueReservierung, kein Nutzer und Fahrzeug gefunden0");
            return false;
        }
        Fahrzeug reserviertesFahrzeug = fahrzeugOpt.get();
        reserviertesFahrzeug.setVerfuegbar(false);
        Nutzer nutzer = nutzerOpt.get();
        Reservierung neueReservierung = Reservierung.builder()
                .fahrzeug(reserviertesFahrzeug)
                .abholOrt(reservierungsDatenDTO.getAbholOrt())
                .abgabeOrt(reservierungsDatenDTO.getAbgabeOrt())
                .endZeit(reservierungsDatenDTO.getEndZeit())
                .startZeit(reservierungsDatenDTO.getStartZeit())
                .nutzer(nutzer)
                .build();

        reservierungRepository.save(neueReservierung);
        log.info("ReservierungService::neueReservierung, Methode ist durchgelaufen");
        return true;
    }

    public Boolean updateReservierung(ReservierungUpdateWrapper reservierungUWrapper){
        log.info("ReservierungService::updateReservierung");
        Optional<Reservierung> reservierungOptional = reservierungRepository.findByReservierungId(reservierungUWrapper.getReservierungId());
        if (reservierungOptional.isEmpty()){
            throw new RuntimeException("Diese Reservierung existiert nicht!");
        }
        Reservierung alteReservierung = reservierungOptional.get();
        alteReservierung.setStartZeit(reservierungUWrapper.getReservierungsDaten().getStartZeit());
        alteReservierung.setEndZeit(reservierungUWrapper.getReservierungsDaten().getEndZeit());
        alteReservierung.setAbholOrt(reservierungUWrapper.getReservierungsDaten().getAbholOrt());
        alteReservierung.setAbgabeOrt(reservierungUWrapper.getReservierungsDaten().getAbgabeOrt());
        reservierungRepository.save(alteReservierung);
        log.info("ReservierungService::updateReservierung, Methode ist durchgalufen");
        return true;

    }


    public Boolean loescheReservierung(long reservierungId){
        Optional<Reservierung> reservierungOptional = reservierungRepository.findByReservierungId(reservierungId);
        if(reservierungOptional.isEmpty()){
            log.error("ReservierungService::loescheReservierung");
            throw new RuntimeException("Reservierung existiert nicht");
        }
        Reservierung reservierung = reservierungOptional.get();
        Fahrzeug fahrzeug = reservierung.getFahrzeug();
        if (fahrzeug != null) {
            fahrzeug.setVerfuegbar(true);
        }
        reservierungRepository.delete(reservierung);
        return true;
    }

}
