package com.swsyspro.carlala.controller;

import com.swsyspro.carlala.data.Tarif;
import com.swsyspro.carlala.helper.datentypen.TarifTyp;
import com.swsyspro.carlala.helper.wrapper.TarifAuswahlWrapper;
import com.swsyspro.carlala.security.JwtUtil;
import com.swsyspro.carlala.service.TarifService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.swsyspro.carlala.helper.constants.StatusCode.STATUS_BAD_REQUEST;
import static com.swsyspro.carlala.helper.constants.StatusCode.STATUS_OK;
import static com.swsyspro.carlala.helper.constants.Strings.FEHLER;

/**
 * Die Klasse stellt die Tarif-Methoden zur Verfuegung
 * */

@Slf4j
@RestController
@RequestMapping("tarife")
public class TarifController
{
    @Autowired
    private TarifService tarifService;
    @Autowired
    private JwtUtil jwtUtil;

    @GetMapping()
    public ResponseEntity<String> getTarife(){
        return ResponseEntity.status(200).body("Alle Möglichen Tarife");
    }

    /**
     * HTTP-GET-Methode fuer die Ausgabe von existierenden Tarife
     * Pfad: localhost:8080/tarife/auswahl
     * @return Liste mit alle Tarifen
     */

    @GetMapping("auswahl")
    public ResponseEntity<List<Tarif>> getTarifAuswahl(){
        List<Tarif> tarifList = tarifService.alleTarife();
        return ResponseEntity.status(STATUS_OK).body(tarifList);
    }

    /**
     * HTTP-POST-Methode
     * Pfad: localhost:8080/tarife/auswahl
     * @param tarifAuswahlWrapper
     * @param request um Jwt-Token zu extrahieren
     * @return String als Bestaetigung
     */

    @PostMapping("auswahl")
    public ResponseEntity<String> postTarifAuwahl(@RequestBody TarifAuswahlWrapper tarifAuswahlWrapper,
                                                  HttpServletRequest request){
        log.info("TarifController::postTarifAuwahl");
        String requestHeader = request.getHeader("Authorization");
        String token = null;
        if (requestHeader != null && requestHeader.startsWith("Bearer ")) {
            token = requestHeader.substring(7);
            log.info("TarifController::postTarifAuwahl, Jwt-Token existiert");
        }
        long nutzerId = jwtUtil.extractUserNutzerId(token);
        TarifTyp tarifArt = tarifAuswahlWrapper.getTarifArt();
        boolean erfolg = tarifService.wechselTarif(nutzerId, tarifArt);

        if (erfolg){
            return ResponseEntity.status(STATUS_OK).body("Ein Tarif wurde ausgewaehlt");
        }
        return ResponseEntity.status(STATUS_BAD_REQUEST).body(FEHLER);
    }
}
