package com.swsyspro.carlala.data;

import lombok.Data;

@Data
public class Adresse {
    private String stadt;
    private String straße;
    private int hausNummer;
    private int plz;
}
