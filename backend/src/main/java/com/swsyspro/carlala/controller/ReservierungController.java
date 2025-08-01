package com.swsyspro.carlala.controller;

import com.swsyspro.carlala.data.Reservierung;
import com.swsyspro.carlala.helper.wrapper.NeueReservierungWrapper;
import com.swsyspro.carlala.helper.wrapper.ReservierungUpdateWrapper;
import com.swsyspro.carlala.helper.wrapper.ReservierungsDatenWrapper;
import com.swsyspro.carlala.security.JwtUtil;
import com.swsyspro.carlala.service.ReservierungService;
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
 * Die Klasse stellt die HTTP-Methoden fuer die Reservierungsfunktion zur Verfuegung
 * */

@Slf4j
@RestController
@RequestMapping("reservierung")
public class ReservierungController
{
    @Autowired
    private ReservierungService reservierungService;
    @Autowired
    private JwtUtil jwtUtil;

    @GetMapping("erstellen")
    public ResponseEntity<String> getNeueReservierung(){
        log.info("ReserveriungController::getNeueReservierung");
        return ResponseEntity.status(STATUS_OK).body("Neue Reservierung erstellen");
    }

    /**
     * HTTP-POST-Methode die den Nutzer eine neue Reservierung erstellen laesst
     * Pfad: localhost:8080/reservierung/erstellen
     * @param reservierungWrapper
     * @param request
     * @return
     */

    @PostMapping("erstellen")
    public ResponseEntity<String> postNeueReservierung(@RequestBody NeueReservierungWrapper reservierungWrapper,
                                                       HttpServletRequest request){
        String requestHeader = request.getHeader("Authorization");
        String token = null;
        if (requestHeader != null && requestHeader.startsWith("Bearer ")) {
            token = requestHeader.substring(7);
        }
        long nutzerId = jwtUtil.extractUserNutzerId(token);
        long fahrzeugId = reservierungWrapper.getFahrzeugId();
        ReservierungsDatenWrapper reservierungsDaten = reservierungWrapper.getReservierungsDaten();
        Boolean erfolg = reservierungService.neueReservierung(reservierungsDaten,nutzerId,fahrzeugId);
        if (erfolg){
            return ResponseEntity.status(STATUS_OK).body("Reservierung wurde erstellt");
        }
        return ResponseEntity.status(STATUS_BAD_REQUEST).body(FEHLER);

    }

    @PostMapping("update")
    public ResponseEntity<String> postReservierungAendern(@RequestBody ReservierungUpdateWrapper reservierungUWrapper){
        Boolean erfolg = reservierungService.updateReservierung(reservierungUWrapper);
        if (erfolg){
            return ResponseEntity.status(STATUS_OK).body("Die gewuenschte Reservierung wurde erneuert!");
        }
        return ResponseEntity.status(STATUS_BAD_REQUEST).body(FEHLER);

    }


    @GetMapping
    public ResponseEntity<List<Reservierung>> getNutzerReservierung(HttpServletRequest request){
        String requestHeader = request.getHeader("Authorization");
        String token = null;
        if (requestHeader != null && requestHeader.startsWith("Bearer ")) {
            token = requestHeader.substring(7); // Extrahiere JWT ohne "Bearer "
        }
        long nutzerId = jwtUtil.extractUserNutzerId(token);
        List<Reservierung> reservierungList = reservierungService.allerReservierungVonNutzer(nutzerId);
        return ResponseEntity.status(STATUS_OK).body(reservierungList);
    }

    @DeleteMapping("loeschen")
    public ResponseEntity<String> postLoescheReservierung(@RequestBody long reservierungId) {
        Boolean erfolg = reservierungService.loescheReservierung(reservierungId);
        if (erfolg){
            return ResponseEntity.status(STATUS_OK).body("Reservierung wurde gelöscht");
        }
        return ResponseEntity.status(STATUS_BAD_REQUEST).body(FEHLER);

    }


}
