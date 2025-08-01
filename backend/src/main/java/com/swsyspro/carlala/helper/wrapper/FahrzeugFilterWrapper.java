package com.swsyspro.carlala.helper.wrapper;

import lombok.Data;

@Data
public class FahrzeugFilterWrapper
{
    private long preisWenigerAls;
    private Boolean schaeden;
    private long sitzPlaetze;
    private String marke;
    private String farbe;
    private String modell;
    private long kilometerStandWenigerAls;

    private Boolean verfuegbar;
    // Getter + Setter für verfuegbar
    public Boolean getVerfuegbar() {
        return verfuegbar;
    }
    public void setVerfuegbar(Boolean verfuegbar) {
        this.verfuegbar = verfuegbar;
    }
}
