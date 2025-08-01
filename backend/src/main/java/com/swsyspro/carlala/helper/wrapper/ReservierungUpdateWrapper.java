package com.swsyspro.carlala.helper.wrapper;

import com.swsyspro.carlala.helper.datentypen.StandtortTyp;
import lombok.Data;

@Data
public class ReservierungUpdateWrapper
{
    private ReservierungsDatenWrapper reservierungsDaten;
    private long reservierungId;
}
