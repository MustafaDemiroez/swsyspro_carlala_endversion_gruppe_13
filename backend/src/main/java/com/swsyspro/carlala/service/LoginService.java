package com.swsyspro.carlala.service;

import com.swsyspro.carlala.data.Nutzer;
import com.swsyspro.carlala.repository.NutzerRepository;
import com.swsyspro.carlala.security.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Slf4j
@Service
public class LoginService
{
    @Autowired
    private NutzerRepository nutzerRepository;

    @Autowired
    private BCryptPasswordEncoder bCryptPasswordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    //Todo Bycrypt Hash passwort

    public String nutzerAnmelden(String email, String passwort){
        log.info("LoginService::nutzerAnmelden");
        Optional<Nutzer> nutzerOpt = nutzerRepository.findByEmail(email);
        if (nutzerOpt.isEmpty()){
            log.error("LoginService::nutzerAnmelden, kein Nutzer gefunden");
            throw new RuntimeException("Es gibt keinen Nutzer mit dieser E-Mail!");
        }
        Nutzer aktuellerNutzer = nutzerOpt.get();
        if(!bCryptPasswordEncoder.matches(passwort, aktuellerNutzer.getNutzerPasswort())){
            log.error("LoginService::nutzerAnmelden, falsches Password");
            throw new RuntimeException("Sie haben ein falsches Passwort eingegeben!");
        }
        String tokenSting = jwtUtil.generateToken(aktuellerNutzer);
        System.out.println(tokenSting);
        return tokenSting;
    }
}
