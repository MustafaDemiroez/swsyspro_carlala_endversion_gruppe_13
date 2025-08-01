package com.swsyspro.carlala.repository;

import com.swsyspro.carlala.data.Fahrzeug;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FahrzeugRepository extends JpaRepository<Fahrzeug, Long>
{
    Optional<Fahrzeug> findByFahrzeugId(long fahrzeugId);
    Optional<Fahrzeug> findByFahrzeugIdAndVerfuegbar(long fahrzeugId, boolean verfuegbar);
    List<Fahrzeug> findByVerfuegbar(Boolean verfuegtbar);
    List<Fahrzeug> findByFarbe(String farbe);
    List<Fahrzeug> findByModell(String modell);
    List<Fahrzeug> findBySitzPlaetze(long sitzplaetze);
    List<Fahrzeug> findByKilometerStandLessThan(long kilometerStand);
}

