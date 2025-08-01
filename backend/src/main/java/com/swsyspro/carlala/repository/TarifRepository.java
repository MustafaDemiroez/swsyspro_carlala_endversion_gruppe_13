package com.swsyspro.carlala.repository;

import com.swsyspro.carlala.data.Tarif;
import com.swsyspro.carlala.helper.datentypen.TarifTyp;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TarifRepository extends JpaRepository<Tarif, Long>
{
    Optional<Tarif> findByTarifId(long tarifId);
    Optional<Tarif> findByTarifName(String tarifName);
    Optional<Tarif> findByTarifArt(TarifTyp tarifArt);
    Optional<Tarif> findByBasisBetrag(Long basisBetrag);
}
