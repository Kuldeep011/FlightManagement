package com.ams.easygo.service;

import com.ams.easygo.dto.carrier.CarrierRequest;
import com.ams.easygo.dto.carrier.CarrierResponse;
import com.ams.easygo.dto.common.PageResponse;
import com.ams.easygo.entity.Carrier;
import com.ams.easygo.exception.BusinessRuleException;
import com.ams.easygo.exception.DuplicateResourceException;
import com.ams.easygo.exception.ResourceNotFoundException;
import com.ams.easygo.repository.CarrierRepository;
import com.ams.easygo.repository.FlightRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CarrierService {

    private static final Logger log = LoggerFactory.getLogger(CarrierService.class);

    private final CarrierRepository carrierRepository;
    private final FlightRepository flightRepository;

    public CarrierService(CarrierRepository carrierRepository, FlightRepository flightRepository) {
        this.carrierRepository = carrierRepository;
        this.flightRepository = flightRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<CarrierResponse> getCarriers(Pageable pageable) {
        return PageResponse.from(carrierRepository.findAll(pageable).map(CarrierResponse::from));
    }

    @Transactional(readOnly = true)
    public CarrierResponse getCarrierById(Long carrierId) {
        Carrier carrier = findCarrierOrThrow(carrierId);
        return CarrierResponse.from(carrier);
    }

    @Transactional
    public CarrierResponse createCarrier(CarrierRequest request) {
        if (carrierRepository.existsByCarrierNameIgnoreCase(request.carrierName().trim())) {
            throw new DuplicateResourceException("Carrier already exists with name: " + request.carrierName());
        }
        Carrier carrier = new Carrier();
        applyRequest(carrier, request);
        Carrier saved = carrierRepository.save(carrier);
        log.info("Created carrier id={} name={}", saved.getCarrierId(), saved.getCarrierName());
        return CarrierResponse.from(saved);
    }

    @Transactional
    public CarrierResponse updateCarrier(Long carrierId, CarrierRequest request) {
        Carrier carrier = findCarrierOrThrow(carrierId);
        String normalizedName = request.carrierName().trim();
        if (!carrier.getCarrierName().equalsIgnoreCase(normalizedName)
                && carrierRepository.existsByCarrierNameIgnoreCase(normalizedName)) {
            throw new DuplicateResourceException("Carrier already exists with name: " + normalizedName);
        }
        applyRequest(carrier, request);
        Carrier updated = carrierRepository.save(carrier);
        log.info("Updated carrier id={}", updated.getCarrierId());
        return CarrierResponse.from(updated);
    }

    @Transactional
    public void deleteCarrier(Long carrierId) {
        Carrier carrier = findCarrierOrThrow(carrierId);
        if (flightRepository.existsByCarrierCarrierId(carrierId)) {
            throw new BusinessRuleException(
                    "Cannot delete carrier " + carrierId + " because flights are still associated with it");
        }
        carrierRepository.delete(carrier);
        log.info("Deleted carrier id={}", carrierId);
    }

    private Carrier findCarrierOrThrow(Long carrierId) {
        return carrierRepository.findById(carrierId)
                .orElseThrow(() -> new ResourceNotFoundException("Carrier not found with id: " + carrierId));
    }

    private void applyRequest(Carrier carrier, CarrierRequest req) {
        carrier.setCarrierName(req.carrierName().trim());
        carrier.setDiscountPercentageThirtyDaysAdvanceBooking(req.discountPercentageThirtyDaysAdvanceBooking());
        carrier.setDiscountPercentageSixtyDaysAdvanceBooking(req.discountPercentageSixtyDaysAdvanceBooking());
        carrier.setDiscountPercentageNinetyDaysAdvanceBooking(req.discountPercentageNinetyDaysAdvanceBooking());
        carrier.setBulkBookingDiscount(req.bulkBookingDiscount());
        carrier.setRefundPercentageForTicketCancellation2DaysBeforeTravelDate(
                req.refundPercentageForTicketCancellation2DaysBeforeTravelDate());
        carrier.setRefundPercentageForTicketCancellation10DaysBeforeTravelDate(
                req.refundPercentageForTicketCancellation10DaysBeforeTravelDate());
        carrier.setRefundPercentageForTicketCancellation20DaysOrMoreBeforeTravelDate(
                req.refundPercentageForTicketCancellation20DaysOrMoreBeforeTravelDate());
        carrier.setSilverUserDiscount(req.silverUserDiscount());
        carrier.setGoldUserDiscount(req.goldUserDiscount());
        carrier.setPlatinumUserDiscount(req.platinumUserDiscount());
    }
}
