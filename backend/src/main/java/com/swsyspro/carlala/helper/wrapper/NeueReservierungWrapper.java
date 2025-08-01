package com.swsyspro.carlala.helper.wrapper;

import lombok.Data;

@Data
public class NeueReservierungWrapper
{
    private ReservierungsDatenWrapper reservierungsDaten;
    private long fahrzeugId;
}
