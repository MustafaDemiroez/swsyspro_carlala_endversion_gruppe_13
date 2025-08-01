package com.swsyspro.carlala.helper.wrapper;

import com.swsyspro.carlala.helper.datentypen.StandtortTyp;
import lombok.Data;

@Data
public class ReservierungsDatenWrapper
{
    private long startZeit;
    private long endZeit;
    private StandtortTyp abholOrt;
    private StandtortTyp abgabeOrt;

}
