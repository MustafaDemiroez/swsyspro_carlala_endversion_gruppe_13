package com.swsyspro.carlala.service;

import com.swsyspro.carlala.data.Nutzer;
import com.swsyspro.carlala.helper.datentypen.NutzerTyp;
import com.swsyspro.carlala.helper.wrapper.NutzerLoeschenWrapper;
import com.swsyspro.carlala.helper.wrapper.NutzerUpdateWrapper;
import com.swsyspro.carlala.repository.NutzerRepository;
import com.swsyspro.carlala.security.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;


@Slf4j
@Service
public class NutzerService
{
    @Autowired
    private NutzerRepository nutzerRepository;
    @Autowired
    private ModelMapper modelMapper;
    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private BCryptPasswordEncoder bCryptPasswordEncoder;

    public List<Nutzer> alleNutzer(String token){
        log.info("NutzerService::alleNutzer");
        String nutzerArt = jwtUtil.extractUserNutzerArt(token);
        if(nutzerArt.equals(NutzerTyp.ADMIN.name()) ||nutzerArt.equals(NutzerTyp.MITARBEITER.name())){
            log.info("NutzerService::alleNutzer, gibt alle Nutzer");
            return nutzerRepository.findAll();
        }
        log.info("NutzerService::alleNutzer, keine Rechte");
        return null;
    }

    public Nutzer gebeNutzerProfil(long nutzerId){
        log.info("NutzerService::gebeNutzerProfil");
        Optional<Nutzer> nutzerOptional = nutzerRepository.findById(nutzerId);
        if (nutzerOptional.isEmpty()){
            log.error("NutzerService::gebeNutzerProfil, Nutzer existiert nicht");
            throw new RuntimeException("Nutzer existiert nicht und besitz somit kein Profil");
        }

        return nutzerOptional.get();
    }

    public Boolean neueNutzer(Nutzer nutzer){
        log.info("NutzerService::neueNutzer");
        Optional<Nutzer> nutzerMitGleicherTelefonNr = nutzerRepository.findByTelefonNr(nutzer.getTelefonNr());
        Optional<Nutzer> nutzerMitGleicherPersoNr = nutzerRepository.findByPersoNr(nutzer.getPersoNr());
        Optional<Nutzer> nutzerMitGleicherFuehrerscheinNr = nutzerRepository.findByFuehrerscheinNr(nutzer.getFuehrerscheinNr());
        nutzer.setNutzerArt(NutzerTyp.KUNDE);
        if(nutzerMitGleicherFuehrerscheinNr.isEmpty() && nutzerMitGleicherPersoNr.isEmpty() && nutzerMitGleicherTelefonNr.isEmpty()){
            log.info("NutzerService::neueNutzer, Nutzer gespeichert");
            nutzerRepository.save(nutzer);
            log.info("NutzerService::neueNutzer, Methode ist durchgelaufen");
            return true;
        }else{
            log.error("NutzerService::neueNutzer, Nummer, Perso oder Fuehrerschein vergeben");
            throw new RuntimeException("Jemand ist mit diese E-Mail, Personummer und Telefonnummer bereits angemeldet!");
        }
    }


    public Boolean updateNutzer(NutzerUpdateWrapper erneuerterNutzer, long nutzerId) {
        log.info("NutzerService::updateNutzer");
        Optional<Nutzer> nutzer = nutzerRepository.findById(nutzerId);
        if(nutzer.isEmpty()){
            throw new RuntimeException("Dieser Nutzer existiert nicht mehr!");
        }
        Nutzer aktuellerNutzer = (Nutzer) nutzer.get();
        if(!(bCryptPasswordEncoder.matches(erneuerterNutzer.getPasswortAlt(), aktuellerNutzer.getNutzerPasswort()))) {
            throw new RuntimeException("Ihr Passwort ist falsch eingegeben!");
        }
        if(!erneuerterNutzer.getNutzerPasswort().isEmpty()) {
            log.info("Kein neues Passwort wurde uebergeben, also wird altes uebernommen");
            String cryptPasswort = bCryptPasswordEncoder.encode(erneuerterNutzer.getNutzerPasswort());
            erneuerterNutzer.setNutzerPasswort(cryptPasswort);
        }else{
            erneuerterNutzer.setNutzerPasswort(aktuellerNutzer.getNutzerPasswort());
        }
        modelMapper.map(erneuerterNutzer, aktuellerNutzer);
        nutzerRepository.save(aktuellerNutzer);
        log.info("NutzerService::updateNutzer, Methode ist durchgelaufen");
        return true;
    }

    public Boolean loescheEigenenNutzer(NutzerLoeschenWrapper nutzerLWrapper, String token){
        log.info("NutzerService::loescheEigenenNutzer");
        String passwort = nutzerLWrapper.getPasswort();
        long nutzerId = (long) jwtUtil.extractUserNutzerId(token);
        Optional<Nutzer> nutzerOptional = nutzerRepository.findById(nutzerId);
        if(nutzerOptional.isEmpty()){
            throw new RuntimeException();
        }
        Nutzer nutzer = nutzerOptional.get();
        if (!bCryptPasswordEncoder.matches(passwort, nutzer.getNutzerPasswort())) {
            throw new RuntimeException("Das Passwort ist falsch");
        }
        nutzerRepository.delete(nutzer);
        log.info("NutzerService::loescheEigenenNutzer, Methode ist durchgelaufen");
        return true;
    }

}
