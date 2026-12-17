package com.ams.easygo.flight.repository;

import com.ams.easygo.flight.entity.Flight;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FlightRepository extends JpaRepository<Flight, Long> {
    @Override @EntityGraph(attributePaths = {"carrier"})
    Page<Flight> findAll(Pageable pageable);

    @Override @EntityGraph(attributePaths = {"carrier"})
    Optional<Flight> findById(Long id);

    boolean existsByCarrierCarrierId(Long carrierId);
}
