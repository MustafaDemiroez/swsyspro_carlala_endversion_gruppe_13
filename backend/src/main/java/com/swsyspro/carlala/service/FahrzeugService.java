package com.swsyspro.carlala.service;

import com.swsyspro.carlala.data.Fahrzeug;
import com.swsyspro.carlala.helper.wrapper.FahrzeugFilterWrapper;
import com.swsyspro.carlala.repository.FahrzeugRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
public class FahrzeugService
{
    @Autowired
    private FahrzeugRepository fahrzeugRepository;

    public List<Fahrzeug> alleNachVerfuagbarkeitFahrzeuge(Boolean verfuegbar){
        log.info("FahrzeugService::alleNachVerfuagbarkeitFahrzeuge");
        return fahrzeugRepository.findByVerfuegbar(verfuegbar);
    }

    public List<Fahrzeug> alleFahrzeuge(){
        log.info("FahrzeugService::alleFahrzeuge");
        return fahrzeugRepository.findAll();
    }

    public List<Fahrzeug> findeFahrzeugeNachFilter(FahrzeugFilterWrapper fFWrapper){
        log.info("FahrzeugService::findeFahrzeugeNachFilter");
        List<Fahrzeug> alleFahrzeuge = alleFahrzeuge();
        List<Fahrzeug> gefilterteFahrzeuge =  new ArrayList<>();
        for (Fahrzeug f : alleFahrzeuge){
            boolean verfuegbarMatch = (fFWrapper.getVerfuegbar() == null) || (f.isVerfuegbar() == fFWrapper.getVerfuegbar()); //angepasst
            if((fFWrapper.getSchaeden() == f.getSchaeden() || fFWrapper.getSchaeden() == null)
                    && (fFWrapper.getFarbe().equalsIgnoreCase(f.getFarbe()) || fFWrapper.getFarbe().isEmpty())
                    && fFWrapper.getKilometerStandWenigerAls() > f.getKilometerStand()
                    && fFWrapper.getPreisWenigerAls() > f.getPreis()
                    && (fFWrapper.getSitzPlaetze() == f.getSitzPlaetze() || fFWrapper.getSitzPlaetze() == 0)
                    && (fFWrapper.getModell().equalsIgnoreCase(f.getModell()) || fFWrapper.getModell().isEmpty())
                    && (fFWrapper.getMarke().equalsIgnoreCase(f.getMarke()) || fFWrapper.getMarke().isEmpty())
                    && verfuegbarMatch) //angepasst
            {
                gefilterteFahrzeuge.add(f);
            }
        }
        return gefilterteFahrzeuge;
    }

    public Fahrzeug findeFahzeugAnhandId(long fahrzeugId){
        Optional<Fahrzeug> fahrzeugOptional = fahrzeugRepository.findByFahrzeugId(fahrzeugId);
        if(fahrzeugOptional.isEmpty()){
            throw new RuntimeException("Kein Fahrzeug mit dieser ID");
        }
        return fahrzeugOptional.get();
    }
//neu
    public void setzeVerfuegbarkeit(Long fahrzeugId, Boolean verfuegbar) {
        Fahrzeug fahrzeug = findeFahzeugAnhandId(fahrzeugId);
        fahrzeug.setVerfuegbar(verfuegbar);
        fahrzeugRepository.save(fahrzeug);
    }

}
