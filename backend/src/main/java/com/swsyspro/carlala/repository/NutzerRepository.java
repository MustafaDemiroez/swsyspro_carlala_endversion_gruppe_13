package com.swsyspro.carlala.repository;

import com.swsyspro.carlala.data.Nutzer;
import com.swsyspro.carlala.helper.datentypen.TarifTyp;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface NutzerRepository extends JpaRepository<Nutzer, Long>
{

    List<Nutzer> findByNachname(String nachname);
    List<Nutzer> findByTarifArt(TarifTyp tarifArt);
    boolean existsByEmail(String email);
    Optional<Nutzer> findByEmail(String email);
    Optional<Nutzer> findById(long nutzerId);
    Optional<Nutzer> findByFuehrerscheinNr(String fuehrerscheinNr);
    Optional<Nutzer> findByPersoNr(String persoNr);
    Optional<Nutzer> findByTelefonNr(String telefonNr);
}
