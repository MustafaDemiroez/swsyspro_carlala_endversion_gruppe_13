package com.swsyspro.carlala.data;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.swsyspro.carlala.helper.datentypen.StandtortTyp;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
@Table(name = "Reservierung")
public class Reservierung
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long reservierungId;

    @Column(nullable = false)
    private Long startZeit;

    @Column(nullable = false)
    private Long endZeit;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private StandtortTyp abholOrt;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private StandtortTyp abgabeOrt;

    @ManyToOne
    @JsonBackReference
    @JoinColumn(name = "nutzer")
    private Nutzer nutzer;

    @OneToOne
    @JoinColumn(name = "fahrzeugId")
    private Fahrzeug fahrzeug;
}
