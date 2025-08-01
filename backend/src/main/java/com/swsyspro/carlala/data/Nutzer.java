package com.swsyspro.carlala.data;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.swsyspro.carlala.helper.datentypen.NutzerTyp;
import com.swsyspro.carlala.helper.datentypen.TarifTyp;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
@Table(name = "Nutzer")
public class Nutzer {
    @Id
    @GeneratedValue()
    private Long nutzerId;
    @Column(nullable = false, unique = true)
    private String email;
    @Column(nullable = false)
    private String nutzerPasswort;
    @Column
    private String nachname;
    @Column
    private String vorname;
    @Enumerated(EnumType.STRING)
    @Column
    private NutzerTyp nutzerArt;
    @Enumerated(EnumType.STRING)
    @Column
    private TarifTyp tarifArt;
    @Column(length = 20, nullable = false, unique = true)
    private String fuehrerscheinNr;
    @Column(length = 20, nullable = false, unique = true)
    private String persoNr;
    @Column(length = 20, nullable = false, unique = true)
    private String telefonNr;
    @JsonManagedReference
    @OneToMany(mappedBy = "nutzer", cascade = CascadeType.ALL)
    private List<Reservierung> nutzerReservierungsListe;

}