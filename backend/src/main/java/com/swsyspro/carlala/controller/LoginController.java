package com.swsyspro.carlala.controller;

import com.swsyspro.carlala.helper.wrapper.LoginDatenWrapper;
import com.swsyspro.carlala.service.LoginService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import static com.swsyspro.carlala.helper.constants.StatusCode.STATUS_OK;

/**
 * Diese Klasse beeinhaltet die HTTP-Methoden fuer das Login auf Controller-Ebene
 * */


@Slf4j
@RestController
@RequestMapping(value = "auth")
public class LoginController
{
    @Autowired
    private LoginService loginService;
    @Autowired
    private BCryptPasswordEncoder bCryptPasswordEncoder;

    @GetMapping(value = "login")
    public ResponseEntity<String> getLogin(){
        log.info("LoginController::getLogin");
        return ResponseEntity.status(STATUS_OK).body("Hier kommt die Login-Seite");
    }

    /**
     * Diese HTTP-POST-Methode ist fuer das Login zustaendig
     * Pfad: localhost:8080/auth/login
     * @param loginData beinhaltet ein Wrapper-Objekt mit Email und Password
     * @return liefert Jtw-Token zurück, welcher fuer die anderen Seitem noetig ist
     */

    @PostMapping(value = "login")
    public ResponseEntity<String> postLogin(@RequestBody LoginDatenWrapper loginData){
        log.info("LoginController::postLogin");
        String token = loginService.nutzerAnmelden(loginData.getEmail(), loginData.getPasswort());
        return ResponseEntity.status(STATUS_OK).body(token);
    }
}
