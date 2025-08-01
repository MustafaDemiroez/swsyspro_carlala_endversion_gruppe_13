package com.swsyspro.carlala.helper.wrapper;

import lombok.Data;

@Data
public class FahrzeugEintragWrapper
{
    private boolean verfuegbar;
    private long preis;
    private String marke;
    private String modell;
    private long sitzPlaetze;
    private long kilometerStand;
    private String farbe;
    private Boolean schaeden;
    private String bildpfad;
}
