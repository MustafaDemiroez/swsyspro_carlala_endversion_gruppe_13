package com.swsyspro.carlala.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Fertig
 * */

@Slf4j
@RestController
@RequestMapping(value = "menue")
public class MenueController
{

    @GetMapping()
    public String getPage(){
        log.info("---------------------------------------------------------------");
        return "WELCOME TO CARLALA";
    }
}
