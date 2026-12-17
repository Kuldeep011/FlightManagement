package com.ams.easygo.flight.repository;

import com.ams.easygo.flight.entity.FlightSchedule;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface FlightScheduleRepository extends JpaRepository<FlightSchedule, Long> {

    @Override @EntityGraph(attributePaths = {"flight", "flight.carrier"})
    Page<FlightSchedule> findAll(Pageable pageable);

    @Override @EntityGraph(attributePaths = {"flight", "flight.carrier"})
    Optional<FlightSchedule> findById(Long id);

    boolean existsByFlightFlightIdAndDateOfTravel(Long flightId, LocalDate dateOfTravel);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT fs FROM FlightSchedule fs JOIN FETCH fs.flight f JOIN FETCH f.carrier " +
           "WHERE f.flightId = :flightId AND fs.dateOfTravel = :dateOfTravel")
    Optional<FlightSchedule> findForUpdateByFlightIdAndDateOfTravel(
            @Param("flightId") Long flightId, @Param("dateOfTravel") LocalDate dateOfTravel);

    @Query("SELECT fs FROM FlightSchedule fs JOIN FETCH fs.flight f JOIN FETCH f.carrier " +
           "WHERE f.flightId = :flightId AND fs.dateOfTravel = :dateOfTravel")
    Optional<FlightSchedule> findWithDetailsByFlightIdAndDateOfTravel(
            @Param("flightId") Long flightId, @Param("dateOfTravel") LocalDate dateOfTravel);

    @Query(
        value = "SELECT fs FROM FlightSchedule fs JOIN FETCH fs.flight f JOIN FETCH f.carrier " +
                "WHERE UPPER(f.origin) = UPPER(:origin) AND UPPER(f.destination) = UPPER(:destination) " +
                "AND fs.dateOfTravel = :dateOfTravel",
        countQuery = "SELECT COUNT(fs) FROM FlightSchedule fs JOIN fs.flight f " +
                     "WHERE UPPER(f.origin) = UPPER(:origin) AND UPPER(f.destination) = UPPER(:destination) " +
                     "AND fs.dateOfTravel = :dateOfTravel"
    )
    Page<FlightSchedule> searchAvailableFlights(
            @Param("origin") String origin,
            @Param("destination") String destination,
            @Param("dateOfTravel") LocalDate dateOfTravel,
            Pageable pageable);
}
