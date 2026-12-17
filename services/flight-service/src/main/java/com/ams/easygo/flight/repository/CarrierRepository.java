package com.ams.easygo.flight.repository;

import com.ams.easygo.flight.entity.Carrier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CarrierRepository extends JpaRepository<Carrier, Long> {
    boolean existsByCarrierNameIgnoreCase(String carrierName);
}
