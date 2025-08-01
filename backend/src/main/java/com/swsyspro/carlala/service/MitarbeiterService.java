package com.swsyspro.carlala.service;

import com.swsyspro.carlala.data.Fahrzeug;
import com.swsyspro.carlala.data.Nutzer;
import com.swsyspro.carlala.data.Reservierung;
import com.swsyspro.carlala.data.Tarif;
import com.swsyspro.carlala.helper.datentypen.NutzerTyp;
import com.swsyspro.carlala.helper.datentypen.TarifTyp;
import com.swsyspro.carlala.helper.wrapper.FahrzeugEintragWrapper;
import com.swsyspro.carlala.repository.FahrzeugRepository;
import com.swsyspro.carlala.repository.NutzerRepository;
import com.swsyspro.carlala.repository.ReservierungRepository;
import com.swsyspro.carlala.repository.TarifRepository;
import com.swsyspro.carlala.security.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
public class MitarbeiterService
{
    @Autowired
    private NutzerRepository nutzerRepository;

    @Autowired
    private FahrzeugRepository fahrzeugRepository;

    @Autowired
    private TarifRepository tarifRepository;

    @Autowired
    private JwtUtil jwtUtil;

    public Boolean neuesFahrzeugEintragen(FahrzeugEintragWrapper fahrzeugEWrapper, String token){
        log.info("MitarbeiterService::neuesFahrzeugEintragen");
        Fahrzeug fahrzeug = Fahrzeug.builder()
                .kilometerStand(fahrzeugEWrapper.getKilometerStand())
                .farbe(fahrzeugEWrapper.getFarbe())
                .marke(fahrzeugEWrapper.getMarke())
                .modell(fahrzeugEWrapper.getModell()).
                sitzPlaetze(fahrzeugEWrapper.getSitzPlaetze())
                .schaeden(fahrzeugEWrapper.getSchaeden())
                .verfuegbar(fahrzeugEWrapper.isVerfuegbar())
                .preis(fahrzeugEWrapper.getPreis())
                .bildPfad(fahrzeugEWrapper.getBildpfad())
                .build();
        String nutzerArt = jwtUtil.extractUserNutzerArt(token);
        if(!(nutzerArt.equals(NutzerTyp.MITARBEITER.name()))) {
            log.error("MitarbeiterService::neuesFahrzeugEintrage, keine Rechte");
            throw new RuntimeException("Sie besitzen keine Rechte um Tarife zu erstellen");
        }
        fahrzeugRepository.save(fahrzeug);
        log.info("MitarbeiterService::neuesFahrzeugEintragen, Methode ist durchgelaufen");
        return true;
    }

    public Boolean eingetragenesFahrzeugLoeschen(long fahrzeugId, String token){
        log.info("MitarbeiterService::eingetragenesFahrzeugLoeschen");
        String nutzerArt = jwtUtil.extractUserNutzerArt(token);
        Optional<Fahrzeug> fahrzeugOptional = fahrzeugRepository.findByFahrzeugId(fahrzeugId);
        if(fahrzeugOptional.isEmpty()){
            log.error("MitarbeiterService::eingetragenesFahrzeugLoeschen, Fahrzeug existiert nicht");
            throw new RuntimeException("Fahrzeug konnt anhand Id nicht gefunden werden");
        }
        if(!(nutzerArt.equals(NutzerTyp.MITARBEITER.name()))){
            log.error("MitarbeiterService::eingetragenesFahrzeugLoeschen, keine Rechte");
            throw new RuntimeException("Sie besitzen keine Rechte um Fahrzeuge zu loeschen");
        }
        fahrzeugRepository.delete(fahrzeugOptional.get());
        log.info("MitarbeiterService::eingetragenesFahrzeugLoeschen, Methode ist durchgelaufen");
        return true;
    }

    public Boolean neuenTarifErstellen(Tarif tarif, String token){
        log.info("MitarbeiterService::neuenTarifErstellen");
        String nutzerArt = jwtUtil.extractUserNutzerArt(token);
        if(uberprufeObTarifExistiert(tarif.getTarifArt())){
           throw new RuntimeException("Es gibt bereits diese Tarifart!");
        }
        if(!(nutzerArt.equals(NutzerTyp.MITARBEITER.name()))) {
            log.error("MitarbeiterService::neuenTarifErstellen, keine Rechte");
            throw new RuntimeException("Sie besitzen keine Rechte um Tarife zu erstellen");
        }
        tarifRepository.save(tarif);
        log.info("MitarbeiterService::neuenTarifErstellen, Methode ist durchgelaufen");
        return true;
    }

    public boolean uberprufeObTarifExistiert(TarifTyp tarifArt){
        log.info("Mitarbeiter::uberprufeObTarifExistiert");
        Optional<Tarif> tarifOptional = tarifRepository.findByTarifArt(tarifArt);
        return tarifOptional.isPresent();
    }


    public List<Nutzer> alleReservierungenUndNutzer (String token) {
        log.info("MitarbeiterService::alleReservierungen");
        String nutzerArt = jwtUtil.extractUserNutzerArt(token);
        if (nutzerArt.equals(NutzerTyp.MITARBEITER.name())) {
            log.info("Die Liste wird zurückgegegen.");
            return nutzerRepository.findAll();
        } else {
            throw new RuntimeException("Keine Mitarbeiterrechte.");
        }
    }
}
