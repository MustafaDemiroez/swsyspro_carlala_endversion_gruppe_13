package com.swsyspro.carlala.data;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 
 */

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
@Table(name = "Fahrzeug")
public class Fahrzeug
{
    //Primärschlüssel zur Identifikation
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long fahrzeugId;
    @Column
    private Long preis;
    @Column
    private boolean verfuegbar;
    @Column(nullable = false)
    private String marke;
    @Column(nullable = false)
    private String modell;
    @Column(nullable = false)
    private long sitzPlaetze;
    @Column(nullable = false)
    private long kilometerStand;
    @Column(nullable = false)
    private String farbe;
    @Column
    private Boolean schaeden;
    @Column
    private String bildPfad;
    //Todo: mappen auf die Reservierung, wenn man vom Fahrzeug aus auf die Reservierung zugreifen möchte
}
