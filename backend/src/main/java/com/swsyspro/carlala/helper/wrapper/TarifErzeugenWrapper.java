package com.swsyspro.carlala.helper.wrapper;

import com.swsyspro.carlala.helper.datentypen.TarifTyp;
import lombok.Data;

@Data
public class TarifErzeugenWrapper
{
    private TarifTyp tarifArt;
    private String tarifName;
    private long basisBetrag;
    private long studenZuschlag;
    private long kilometerZuschlag;
}
