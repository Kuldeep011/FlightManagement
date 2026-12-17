package com.ams.easygo.repository;

import com.ams.easygo.entity.Carrier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CarrierRepository extends JpaRepository<Carrier, Long> {
    boolean existsByCarrierNameIgnoreCase(String carrierName);
    Optional<Carrier> findByCarrierNameIgnoreCase(String carrierName);
}
