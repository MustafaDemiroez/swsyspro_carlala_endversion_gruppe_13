package com.swsyspro.carlala.controller;

import com.swsyspro.carlala.data.Nutzer;
import com.swsyspro.carlala.helper.wrapper.NutzerLoeschenWrapper;
import com.swsyspro.carlala.helper.wrapper.NutzerUpdateWrapper;
import com.swsyspro.carlala.service.NutzerService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import static com.swsyspro.carlala.helper.constants.StatusCode.STATUS_BAD_REQUEST;
import static com.swsyspro.carlala.helper.constants.StatusCode.STATUS_OK;
import static com.swsyspro.carlala.helper.constants.Strings.FEHLER;

/**
 * Die Klasse ProfilController beinhaltet alle Methoden, um die Nutzerdaten einzusehen, zu aendern und loeschen
 * */

@Slf4j
@RestController
@RequestMapping(value = "profil")
public class ProfilController
{
    @Autowired
    private NutzerService nutzerService;

    /**
     *
     * Pfad: localhost:8080/profil
     * @param authentication um die nutzerId aus dem Token zu extrahieren
     * @return
     */
    @GetMapping()
    public ResponseEntity<Nutzer> getNutzerProfil(Authentication authentication){
        log.info("ProfilController::getNutzerProfil");
        long nutzerId = (long) authentication.getPrincipal();
        return ResponseEntity.status(STATUS_OK).body(nutzerService.gebeNutzerProfil(nutzerId));
    }

    /**
     * HTTP-POST-Methode, um Nutzerdaten zu aktualisieren
     * Pfad: localhost:8080/profil/update
     * @param nutzerUWrapper Wrapper mit Attribute mit neuen Daten
     * @param authentication um die nutzerId zu extrahieren
     * @return String als Bestaetigung
     */

    @PostMapping("update")
    public ResponseEntity<String> updateNutzerDaten(@RequestBody NutzerUpdateWrapper nutzerUWrapper,
                                                    Authentication authentication) {
        log.info("ProfilController::updateNutzerDaten");
        long nutzerId = (long) authentication.getPrincipal();
        Boolean erfolg = nutzerService.updateNutzer(nutzerUWrapper, nutzerId);
        if (erfolg){
            return ResponseEntity.status(STATUS_OK).body("Die Nutzerdaten wurden erfolgreich aktualisiert!");
        }
        return ResponseEntity.status(STATUS_BAD_REQUEST).body(FEHLER);

    }

    /**
     *
     * @param nutzerLWrapper
     * @param request
     * @return
     */

    @DeleteMapping("loeschen")
    public ResponseEntity<String> postAccountLoeschen(@RequestBody NutzerLoeschenWrapper nutzerLWrapper,
                                                      HttpServletRequest request){
        log.info("ProfilController::postAccountLoeschen");
        String requestHeader = request.getHeader("Authorization");
        String token = null;
        if (requestHeader != null && requestHeader.startsWith("Bearer ")) {
            token = requestHeader.substring(7);
            log.info("ProfilController::postAccountLoeschen, Token existiert");
        }
        Boolean erfolg = nutzerService.loescheEigenenNutzer(nutzerLWrapper, token);
        if (erfolg){
            log.info("ProfilController::postAccountLoeschen, Nutzer konnte geloescht werden");
            return ResponseEntity.status(STATUS_OK).body("Ihr Account wurde geloescht");
        }
        log.info("ProfilController::postAccountLoeschen, Nutzer konnte nicht geloescht werden");
        return ResponseEntity.status(STATUS_BAD_REQUEST).body("Ihr Account konnte nicht geloescht werden");

    }

}
