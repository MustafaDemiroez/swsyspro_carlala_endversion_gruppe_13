package com.swsyspro.carlala.helper.wrapper;

import lombok.Data;

@Data
public class NutzerUpdateWrapper
{
    private String passwortAlt;
    private String nutzerPasswort;
    private String email;
    private String nachname;
    private String vorname;
    private String fuehrerscheinNr;
    private String persoNr;
    private String telefonNr;
}
