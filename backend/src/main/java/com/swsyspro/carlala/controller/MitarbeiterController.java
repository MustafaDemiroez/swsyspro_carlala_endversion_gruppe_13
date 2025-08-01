package com.swsyspro.carlala.controller;

import com.swsyspro.carlala.data.Nutzer;
import com.swsyspro.carlala.data.Reservierung;
import com.swsyspro.carlala.data.Tarif;
import com.swsyspro.carlala.helper.datentypen.NutzerTyp;
import com.swsyspro.carlala.helper.datentypen.TarifTyp;
import com.swsyspro.carlala.helper.wrapper.FahrzeugEintragWrapper;
import com.swsyspro.carlala.helper.wrapper.TarifErzeugenWrapper;
import com.swsyspro.carlala.helper.wrapper.TarifLoeschenWrapper;
import com.swsyspro.carlala.security.JwtUtil;
import com.swsyspro.carlala.service.MitarbeiterService;
import com.swsyspro.carlala.service.TarifService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.coyote.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.swsyspro.carlala.helper.constants.StatusCode.*;
import static com.swsyspro.carlala.helper.constants.Strings.FEHLER;

/**
 * Diese Klasse beinhaltet die Funktionen der Mitarbeiter auf Controller-Ebene.
 */

@Slf4j
@RestController
@RequestMapping("mitarbeiter")
public class MitarbeiterController
{
    @Autowired
    private MitarbeiterService mitarbeiterService;
    @Autowired
    private TarifService tarifService;
    @Autowired
    private JwtUtil jwtUtil;

    @GetMapping("tarif")
    public ResponseEntity<String> getTarifPage(HttpServletRequest request) {
        log.info("MitarbeiterController::getTarifPage");
        String requestHeader = request.getHeader("Authorization");
        String token = null;
        if (requestHeader != null && requestHeader.startsWith("Bearer ")) {
            token = requestHeader.substring(7);
            log.info("MitarbeiterController::getTarifPage, Token ist gegeben");
        }
        String nutzerArt = jwtUtil.extractUserNutzerArt(token);
        if (nutzerArt.equals(NutzerTyp.MITARBEITER.name())) {
            log.info("MitarbeiterController::getTarifPage, Nutzer besitzt die Mitarbeiter-Rechte");
            return ResponseEntity.status(STATUS_OK).body("Hier kann der Mitarbeiter Tarife zur verfügung stellen");
        }
        log.info("MitarbeiterController::getTarifPage, Nutzer besitzt keine Mitarbeiter-Rechte");
        return ResponseEntity.status(STATUS_UNAUTHORIZED).body("Sie dürfen auf diese Seite nicht zugreifen");
    }

    /**
     * Diese HTTP-POST-Methode erlaubt es Nutzern mit Mitarbeiter-Rechten neue Tarif hinzuzufuegen
     * Pfad: localhost:8080/mitarbaiter/tarif/neu
     * @param request aus dem Request-Obejekt wird der Token extrahiert
     * @param tarifWrapper aus dem Wrapper werden die Atrribute fuer den Tarif uebergeben
     * @return String als Bestaetigung
     */

    @PostMapping("tarif/neu")
    public ResponseEntity<String> postTarifNeu(@RequestBody TarifErzeugenWrapper tarifWrapper,
                                            HttpServletRequest request){
        log.info("MitarbeiterController::postTarifNeu");
        String requestHeader = request.getHeader("Authorization");
        String token = null;
        if (requestHeader != null && requestHeader.startsWith("Bearer ")) {
            log.info("MitarbeiterController::postTarifNeu, Token existiert");
            token = requestHeader.substring(7);
            System.out.println(token);
        }
            Tarif tarif = Tarif.builder()
                    .tarifName(tarifWrapper.getTarifName())
                    .tarifArt(tarifWrapper.getTarifArt())
                    .basisBetrag(tarifWrapper.getBasisBetrag())
                    .kilometerZuschlag(tarifWrapper.getKilometerZuschlag())
                    .studenZuschlag(tarifWrapper.getStudenZuschlag())
                    .build();
        Boolean erfolg = mitarbeiterService.neuenTarifErstellen(tarif, token);
        log.info("MitarbeiterController::postTarif, Tarif wurde erfolgreich erstellt");
        if (erfolg){
            return ResponseEntity.status(STATUS_OK).body("Neuer Tarif wurde hinzugefügt");
        }
        return ResponseEntity.status(STATUS_BAD_REQUEST).body(FEHLER);
    }

    /**
     * HTTP-POST-Methode erlaubt es Tarife zu loeschen, wenn der Nutzer Mitarbeiter-Rechte besitzt
     * Pfad: localhost:8080/tarif/loeschen
     * @param tarifLWrapper beinhaltet Attribute zum Uebergeben
     * @param request Request-Objekt, um Jwt-Token zu extrahieren
     * @return String als Bestaetigung
     */

    @DeleteMapping("tarif/loeschen")
    public ResponseEntity<String> postTarifLoeschen(@RequestBody TarifLoeschenWrapper tarifLWrapper,
                                            HttpServletRequest request){
        log.info("MitarbeiterController::postTarifLoeschen");
        String requestHeader = request.getHeader("Authorization");
        String token = null;
        if (requestHeader != null && requestHeader.startsWith("Bearer ")) {
            token = requestHeader.substring(7);
            log.info("MitarbeiterController::postTarifLoeschen, Token existiert");
        }
        TarifTyp tarifArt = tarifLWrapper.getTarifArt();
        Boolean erfolg = tarifService.loescheTarif(tarifArt, token);
        log.info("MitarbeiterController::postTarif, Tarif wurde erfolgreich geloescht");
        if (erfolg){
            return ResponseEntity.status(STATUS_OK).body("Tarif wurde geloescht");
        }
        return ResponseEntity.status(STATUS_BAD_REQUEST).body(FEHLER);
    }

    @GetMapping("fahrzeuge")
    public ResponseEntity<String> getAdminFarhezeugePage(HttpServletRequest request){
        log.info("MitarbeiterController::getAdminFarhezeugePage");
        String requestHeader = request.getHeader("Authorization");
        String token = null;
        if (requestHeader != null && requestHeader.startsWith("Bearer ")) {
            token = requestHeader.substring(7);
            log.info("MitarbeiterController::getAdminFarhezeugePage, Token existiert");
        }
        String nutzerArt = jwtUtil.extractUserNutzerArt(token);
        if (nutzerArt.equals(NutzerTyp.MITARBEITER.name())) {
            return ResponseEntity.status(STATUS_OK).body("Hier kann der Admin Fahreuge eintragen");
        }
        return ResponseEntity.status(STATUS_UNAUTHORIZED).body("Sie dürfen auf diese Seite nicht zugreifen");
    }


    /**
     * Die HTTP-POST-Methode, um Fahrzeuge neu einzutragen, wenn mit Mitarbeiterrechte besitzt.
     * @param fahrzeug Wrapper, um die Attribute fuer das Fahrzeug zu übermitteltn
     * {@link FahrzeugEintragWrapper}
     * @param request Request-Objekt, um den Jwt-Token zu extrahieren
     * @return String mit Bestaetigung
     */

    @PostMapping("fahrzeuge")
    public ResponseEntity<String> postFahrzeugeHinzufügen(@RequestBody FahrzeugEintragWrapper fahrzeug,
                                                          HttpServletRequest request){
        log.info("");
        String requestHeader = request.getHeader("Authorization");
        String token = null;
        if (requestHeader != null && requestHeader.startsWith("Bearer ")) {
            token = requestHeader.substring(7);
        }
        Boolean erfolg =  mitarbeiterService.neuesFahrzeugEintragen(fahrzeug, token);
        if (erfolg){
            return ResponseEntity.status(STATUS_OK).body("Neues Fahrzeug wurde eingetragen!");
        }
        return ResponseEntity.status(STATUS_BAD_REQUEST).body(FEHLER);
    }

    @DeleteMapping("fahrzeuge/loeschen")
    public ResponseEntity<String> deleteFahrzeuge(@RequestParam long fahrzeugId,
                                                  HttpServletRequest request){
        log.info("MitarbeiterController::deleteFahrzeuge");
        String requestHeader = request.getHeader("Authorization");
        String token = null;
        if (requestHeader != null && requestHeader.startsWith("Bearer ")) {
            token = requestHeader.substring(7);
        }
        Boolean erfolg = mitarbeiterService.eingetragenesFahrzeugLoeschen(fahrzeugId, token);
        if (erfolg){
            return ResponseEntity.status(STATUS_OK).body("Fahrzeug wurde geloescht");
        }
        return ResponseEntity.status(STATUS_BAD_REQUEST).body(FEHLER);


    }

    @GetMapping("reservierungen")
    public ResponseEntity<List<Nutzer>> getAlleReservierungenUndNutzer(HttpServletRequest request) {
        log.info("MitarbeiterController::getAlleReservierungenUndNutzer");
        String requestHeader = request.getHeader("Authorization");
        String token = null;
        if (requestHeader != null && requestHeader.startsWith("Bearer ")) {
            token = requestHeader.substring(7);
        }
        return ResponseEntity.status(STATUS_OK).body(mitarbeiterService.alleReservierungenUndNutzer(token));
    }

}
