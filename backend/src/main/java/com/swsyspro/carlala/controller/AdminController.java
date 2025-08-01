package com.swsyspro.carlala.controller;

import com.swsyspro.carlala.data.Nutzer;
import com.swsyspro.carlala.helper.datentypen.NutzerTyp;
import com.swsyspro.carlala.security.JwtUtil;
import com.swsyspro.carlala.service.MitarbeiterService;
import com.swsyspro.carlala.service.NutzerService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.swsyspro.carlala.helper.constants.StatusCode.STATUS_OK;
import static com.swsyspro.carlala.helper.constants.StatusCode.STATUS_UNAUTHORIZED;

/**
 * Die Klassen definiert die HTTP-Methoden fuer den Admin und beinhaltet alle Methoden,
 * welche Admin-Nutzer benoetigen
 */

@Slf4j
@RestController
@RequestMapping(value = "admin")
public class AdminController
{
    @Autowired
    private MitarbeiterService mitarbeiterService;
    @Autowired
    private NutzerService nutzerService;
    @Autowired
    private JwtUtil jwtUtil;

    /**
     * Diese HTTP-GET-Methode gibt die Startseite für die Admins
     * Pfad: localhost:8080/admin
     * @param request uebergebene Parameter, um den Jwt-Token zu extrahieren.
     * @return rueckgabe
     */

    @GetMapping()
    public ResponseEntity<String> getAdminPage(HttpServletRequest request) {
        String requestHeader = request.getHeader("Authorization");
        String token = null;
        if (requestHeader != null && requestHeader.startsWith("Bearer ")) {
            token = requestHeader.substring(7);
        }
        String nutzerArt = jwtUtil.extractUserNutzerArt(token);
        if (nutzerArt.equals(NutzerTyp.ADMIN.name())) {
            return ResponseEntity.status(STATUS_OK).body("Hier befindet sich die Admin-Seite");
        }
        return ResponseEntity.status(STATUS_UNAUTHORIZED).body("Sie dürfen auf diese Seite nicht zugreifen");
    }

    /**
     * Diese HTTP-GET-Methode gibt alle Nutzer, welche Registriert sind aus,
     * unter der Bedingung, dass der angemeldete Nutzer ein Admin ist.
     * Die Nutzer-Art wird mithilfe des Jwt-Token ueberprueft.
     * Pfad: localhost:8080/admin/nutzer
     * @param request
     * @return List mit Nutzer-Objekten
     */
    @GetMapping("nutzer")
    public ResponseEntity<List<Nutzer>> getAdminNutzerPage(HttpServletRequest request){
        String requestHeader = request.getHeader("Authorization");
        String token = null;
        if (requestHeader != null && requestHeader.startsWith("Bearer ")) {
            token = requestHeader.substring(7);
        }
        List<Nutzer> alleNutzer = nutzerService.alleNutzer(token);
        return ResponseEntity.status(STATUS_OK).body(alleNutzer);
    }

}
