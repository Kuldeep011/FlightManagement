package com.ams.easygo.flight.service;

import com.ams.easygo.flight.dto.CarrierRequest;
import com.ams.easygo.flight.dto.CarrierResponse;
import com.ams.easygo.flight.dto.common.PageResponse;
import com.ams.easygo.flight.entity.Carrier;
import com.ams.easygo.flight.exception.BusinessRuleException;
import com.ams.easygo.flight.exception.DuplicateResourceException;
import com.ams.easygo.flight.exception.ResourceNotFoundException;
import com.ams.easygo.flight.repository.CarrierRepository;
import com.ams.easygo.flight.repository.FlightRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CarrierService {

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
    public CarrierResponse getCarrierById(Long id) {
        return CarrierResponse.from(findOrThrow(id));
    }

    @Transactional
    public CarrierResponse createCarrier(CarrierRequest req) {
        if (carrierRepository.existsByCarrierNameIgnoreCase(req.carrierName().trim())) {
            throw new DuplicateResourceException("Carrier already exists: " + req.carrierName());
        }
        Carrier c = new Carrier();
        apply(c, req);
        return CarrierResponse.from(carrierRepository.save(c));
    }

    @Transactional
    public CarrierResponse updateCarrier(Long id, CarrierRequest req) {
        Carrier c = findOrThrow(id);
        String name = req.carrierName().trim();
        if (!c.getCarrierName().equalsIgnoreCase(name) && carrierRepository.existsByCarrierNameIgnoreCase(name)) {
            throw new DuplicateResourceException("Carrier already exists: " + name);
        }
        apply(c, req);
        return CarrierResponse.from(carrierRepository.save(c));
    }

    @Transactional
    public void deleteCarrier(Long id) {
        Carrier c = findOrThrow(id);
        if (flightRepository.existsByCarrierCarrierId(id)) {
            throw new BusinessRuleException("Cannot delete carrier " + id + " because flights are associated with it");
        }
        carrierRepository.delete(c);
    }

    private Carrier findOrThrow(Long id) {
        return carrierRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Carrier not found with id: " + id));
    }

    private void apply(Carrier c, CarrierRequest req) {
        c.setCarrierName(req.carrierName().trim());
        c.setDiscountPercentageThirtyDaysAdvanceBooking(req.discountPercentageThirtyDaysAdvanceBooking());
        c.setDiscountPercentageSixtyDaysAdvanceBooking(req.discountPercentageSixtyDaysAdvanceBooking());
        c.setDiscountPercentageNinetyDaysAdvanceBooking(req.discountPercentageNinetyDaysAdvanceBooking());
        c.setBulkBookingDiscount(req.bulkBookingDiscount());
        c.setRefundPercentageForTicketCancellation2DaysBeforeTravelDate(req.refundPercentageForTicketCancellation2DaysBeforeTravelDate());
        c.setRefundPercentageForTicketCancellation10DaysBeforeTravelDate(req.refundPercentageForTicketCancellation10DaysBeforeTravelDate());
        c.setRefundPercentageForTicketCancellation20DaysOrMoreBeforeTravelDate(req.refundPercentageForTicketCancellation20DaysOrMoreBeforeTravelDate());
        c.setSilverUserDiscount(req.silverUserDiscount());
        c.setGoldUserDiscount(req.goldUserDiscount());
        c.setPlatinumUserDiscount(req.platinumUserDiscount());
    }
}
