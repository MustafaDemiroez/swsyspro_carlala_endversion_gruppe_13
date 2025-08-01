package com.swsyspro.carlala.service;

import com.swsyspro.carlala.data.Nutzer;
import com.swsyspro.carlala.data.Tarif;
import com.swsyspro.carlala.helper.datentypen.NutzerTyp;
import com.swsyspro.carlala.helper.datentypen.TarifTyp;
import com.swsyspro.carlala.repository.NutzerRepository;
import com.swsyspro.carlala.repository.TarifRepository;
import com.swsyspro.carlala.security.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

import static com.swsyspro.carlala.helper.constants.Strings.FEHLER;
import static com.swsyspro.carlala.helper.constants.Strings.TARIF_WECHSEL_BESTAETIGUNG;

@Slf4j
@Service
public class TarifService
{
    @Autowired
    private TarifRepository tarifRepository;
    @Autowired
    private NutzerRepository nutzerRepository;
    @Autowired
    private JwtUtil jwtUtil;

    public List<Tarif> alleTarife(){
        log.info("TarifService::alleTarife");
        return tarifRepository.findAll();
    }

    public Boolean wechselTarif(long nutzerId, TarifTyp neueTarifArt){
        log.info("TarifService::wechselTarif");
        Optional<Nutzer> nutzer = nutzerRepository.findById(nutzerId);
        if(nutzer.isEmpty()){
            log.error("TarifService::wechselTarif, Nutzer wurde nicht gefunden");
            throw new RuntimeException("Nutzer existiert nicht");
        }
        Nutzer existierenderNutzer = nutzer.get();
        existierenderNutzer.setTarifArt(neueTarifArt);
        nutzerRepository.save(existierenderNutzer);
        log.info("TarifService::wechselTarif, Methode ist durchgelaufen");
        return true;
    }

    //Todo: Optional in MitarbeiterController
    public boolean loescheTarif(TarifTyp tarifArt, String token){
        log.info("TarifService::loescheTarif");
        Optional<Tarif> tarifOptional = tarifRepository.findByTarifArt(tarifArt);
        if(tarifOptional.isEmpty()){
            log.error("TarifService::loescheTarif, Tarif existiert nicht");
            throw new RuntimeException("Tarif wurde nicht gefunden");
        }
        String nutzerArt = jwtUtil.extractUserNutzerArt(token);
        if (!(nutzerArt.equals(NutzerTyp.MITARBEITER.name()))){
            throw new RuntimeException("Sie sind nicht dazu berechtigt Tarife zu loeschen");
        }
        Tarif tarif = tarifOptional.get();
        tarifRepository.delete(tarif);
        log.info("TarifService::loescheTarif, Methode ist durchgelaufen");
        return true;
    }

}
