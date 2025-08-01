package com.swsyspro.carlala.repository;

import com.swsyspro.carlala.data.Nutzer;
import com.swsyspro.carlala.data.Reservierung;
import com.swsyspro.carlala.helper.datentypen.StandtortTyp;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReservierungRepository extends JpaRepository<Reservierung, Long>
{
    Optional<Reservierung> findByReservierungId(long reservierungsId);
    List<Reservierung> findByAbholOrt(StandtortTyp anholOrt);
    List<Reservierung> findByAbgabeOrt(StandtortTyp abgabeOrt);
    List<Reservierung> findByStartZeit(long startZeit);
    List<Reservierung> findByNutzer(Nutzer nutzer);

}
