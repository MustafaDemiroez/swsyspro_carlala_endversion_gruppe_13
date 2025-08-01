package com.swsyspro.carlala.controller;

import com.swsyspro.carlala.data.Fahrzeug;
import com.swsyspro.carlala.helper.wrapper.FahrzeugFilterWrapper;
import com.swsyspro.carlala.service.FahrzeugService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.swsyspro.carlala.helper.constants.StatusCode.STATUS_OK;
/**
 * Die Klassen definiert die HTTP-Methoden fuer den Admin und beinhaltet alle Methoden
 */

@Slf4j
@RestController
@RequestMapping(value = "fahrzeug")
public class FahrzeugController
{
    @Autowired
    private FahrzeugService fahrzeugService;

    /**
     * Diese HTTP-GET-Methode gibt die Startseite für die Admins
     * Pfad: localhost:8080/fahrzeug
     * @return rueckgabe
     */
    @GetMapping
    public ResponseEntity<List<Fahrzeug>> getAllFahrzeuge(){
        log.info("FahrzeugController::getAllFahrzeuge");
        List<Fahrzeug> alleFahrzeuge = fahrzeugService.alleFahrzeuge();
        return ResponseEntity.status(STATUS_OK).body(alleFahrzeuge);

    }

    @GetMapping("{id}")
    public ResponseEntity<Fahrzeug> getFahrzeugById(@PathVariable("id") Long fahrzeugId){
        log.info("FahrzeugController::getFahrzeugById");
        Fahrzeug fahrzeug = fahrzeugService.findeFahzeugAnhandId(fahrzeugId);
        return ResponseEntity.status(STATUS_OK).body(fahrzeug);
    }

    /**
     * HTTP-GET-Methode gibt die Startseite fuer die gefilterten Fahrzeuge
     * Pfad: localhost:8080/fahrzeug/filter
     * @return gibt String als Bestaetigung
     */

    @GetMapping("filter")
    public ResponseEntity<String> getFilterPage(){
        log.info("FahrzeugController::getFilterPage");
        return ResponseEntity.status(STATUS_OK).body("Hier können sie Fahrzeuge filtern:");
    }

    /**
     * HTTP-POST-Methode erlaubt die Fahr
     * Pfad: localhost:8080/fahrzeug/filter
     * @param fahrzeugFWrapper beinhaltet Attribute, welche gefiltert werden
     * @return List mit gefilterten Fahrzeugen
     */

    @PostMapping("filter")
    public ResponseEntity<List<Fahrzeug>> postFilterFahrzeuge(@RequestBody FahrzeugFilterWrapper fahrzeugFWrapper){
        log.info("FahrzeugController::postFilterFahrzeuge");
        log.info("Filter: {}", fahrzeugFWrapper);
        List<Fahrzeug> filterteFahrzeugeList =  fahrzeugService.findeFahrzeugeNachFilter(fahrzeugFWrapper);
        return ResponseEntity.status(STATUS_OK).body(filterteFahrzeugeList);
    }
//neu
    @PutMapping("/verfuegbarkeit")
    public ResponseEntity<String> aendereVerfuegbarkeit(
            @RequestParam Long fahrzeugId,
            @RequestParam Boolean verfuegbar) {
        fahrzeugService.setzeVerfuegbarkeit(fahrzeugId, verfuegbar);
        return ResponseEntity.status(STATUS_OK).body("Verfügbarkeit aktualisiert");
    }


}
