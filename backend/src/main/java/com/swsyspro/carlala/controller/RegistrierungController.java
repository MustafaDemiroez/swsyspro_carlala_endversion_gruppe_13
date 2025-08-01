package com.swsyspro.carlala.controller;

import com.swsyspro.carlala.data.Nutzer;
import com.swsyspro.carlala.helper.wrapper.RegistrierungWrapper;
import com.swsyspro.carlala.service.NutzerService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import static com.swsyspro.carlala.helper.constants.StatusCode.STATUS_BAD_REQUEST;
import static com.swsyspro.carlala.helper.constants.StatusCode.STATUS_OK;
import static com.swsyspro.carlala.helper.constants.Strings.FEHLER;

/**
 * Die Klasse RegistierungsController beinhaltet Methoden um sich zu Registieren
 * */

@Slf4j
@RestController
@RequestMapping("auth")
public class RegistrierungController
{
     @Autowired
     private BCryptPasswordEncoder bCryptPasswordEncoder;
     @Autowired
     private NutzerService nutzerService;

    /**
     * HTTP-POST-Methode fuer die Registrierung von neuen Nutzern
     * Pfad: localhost:8080/auth/registrierung
     * @param registrierungWrapper beinhaltet Daten die zum Registrieren noetwendig sind
     * @return String als Bestaetigung
     */

    @PostMapping("registrierung")
    public ResponseEntity<String> nutzerRegistrieren(@RequestBody RegistrierungWrapper registrierungWrapper){
        log.info("RegistrierungController::nutzerRegistrieren");
        String cryptPasswort = bCryptPasswordEncoder.encode(registrierungWrapper.getPasswort());
        Nutzer neuerNutzer = Nutzer.builder()
                .nutzerPasswort(cryptPasswort).
                email(registrierungWrapper.getEmail()).
                nachname(registrierungWrapper.getNachname()).
                vorname(registrierungWrapper.getVorname()).
                fuehrerscheinNr(registrierungWrapper.getFuehrerscheinNr()).
                persoNr(registrierungWrapper.getPersoNr()).
                telefonNr(registrierungWrapper.getTelefonNr()).
                build();
        Boolean erfolg = nutzerService.neueNutzer(neuerNutzer);
        if (erfolg){
            return ResponseEntity.status(STATUS_OK).body("Erfolgreiche Registrierung");
        }
        return ResponseEntity.status(STATUS_BAD_REQUEST).body(FEHLER);
    }

    @GetMapping("registrierung")
    public String getRegisPage(){
        return "Hier können sich neue Kunden registrieren";
    }

}
