package com.swsyspro.carlala.data;

import com.swsyspro.carlala.helper.datentypen.TarifTyp;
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
@Table(name = "Tarif")
public class Tarif {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long tarifId;
    @Column(nullable = false)
    private String tarifName;
    @Enumerated(EnumType.STRING)
    @Column
    private TarifTyp tarifArt;
    @Column
    private Long basisBetrag;
    @Column
    private Long studenZuschlag;
    @Column
    private Long kilometerZuschlag;
}
