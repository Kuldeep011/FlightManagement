package com.ams.easygo.flight.config;

import com.ams.easygo.flight.entity.Carrier;
import com.ams.easygo.flight.entity.Flight;
import com.ams.easygo.flight.entity.FlightSchedule;
import com.ams.easygo.flight.repository.CarrierRepository;
import com.ams.easygo.flight.repository.FlightRepository;
import com.ams.easygo.flight.repository.FlightScheduleRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;

@Component
@Profile({"dev", "local", "default"})
public class FlightDataInitializer implements CommandLineRunner {

    private final CarrierRepository carrierRepository;
    private final FlightRepository flightRepository;
    private final FlightScheduleRepository scheduleRepository;

    public FlightDataInitializer(
            CarrierRepository carrierRepository,
            FlightRepository flightRepository,
            FlightScheduleRepository scheduleRepository) {
        this.carrierRepository = carrierRepository;
        this.flightRepository = flightRepository;
        this.scheduleRepository = scheduleRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (carrierRepository.count() == 0) {
            Carrier airIndia = createCarrier("Air India", 5, 10, 15, 5, 50, 25, 10, 5, 10, 15);
            Carrier indigo = createCarrier("IndiGo", 4, 8, 12, 4, 60, 30, 15, 3, 7, 12);
            Carrier vistara = createCarrier("Vistara", 6, 12, 18, 6, 40, 20, 10, 5, 10, 15);

            Flight f1 = createFlight("AI-202", airIndia, "DEL", "BOM", 5800, 120, 24, 8);
            Flight f2 = createFlight("6E-514", indigo, "DEL", "BOM", 4950, 150, 12, 0);
            Flight f3 = createFlight("UK-811", vistara, "BOM", "BLR", 4600, 110, 20, 6);
            Flight f4 = createFlight("AI-409", airIndia, "BLR", "DEL", 6400, 130, 24, 8);

            LocalDate tomorrow = LocalDate.now().plusDays(1);
            for (int i = 0; i < 5; i++) {
                LocalDate date = tomorrow.plusDays(i);
                createSchedule(f1, date, LocalTime.of(8, 30), LocalTime.of(6, 15));
                createSchedule(f2, date, LocalTime.of(14, 10), LocalTime.of(11, 55));
                createSchedule(f3, date, LocalTime.of(18, 45), LocalTime.of(17, 0));
                createSchedule(f4, date, LocalTime.of(21, 15), LocalTime.of(18, 30));
            }
        }
    }

    private Carrier createCarrier(String name, double d30, double d60, double d90, double bulk,
                                  double r2, double r10, double r20, double silver, double gold, double platinum) {
        Carrier c = new Carrier();
        c.setCarrierName(name);
        c.setDiscountPercentageThirtyDaysAdvanceBooking(d30);
        c.setDiscountPercentageSixtyDaysAdvanceBooking(d60);
        c.setDiscountPercentageNinetyDaysAdvanceBooking(d90);
        c.setBulkBookingDiscount(bulk);
        c.setRefundPercentageForTicketCancellation2DaysBeforeTravelDate(r2);
        c.setRefundPercentageForTicketCancellation10DaysBeforeTravelDate(r10);
        c.setRefundPercentageForTicketCancellation20DaysOrMoreBeforeTravelDate(r20);
        c.setSilverUserDiscount(silver);
        c.setGoldUserDiscount(gold);
        c.setPlatinumUserDiscount(platinum);
        return carrierRepository.save(c);
    }

    private Flight createFlight(String name, Carrier carrier, String origin, String dest,
                                double fare, int eco, int biz, int exec) {
        Flight f = new Flight();
        f.setFlightName(name);
        f.setCarrier(carrier);
        f.setOrigin(origin);
        f.setDestination(dest);
        f.setAirFare(fare);
        f.setSeatCapacityEconomyClass(eco);
        f.setSeatCapacityBusinessClass(biz);
        f.setSeatCapacityExecutiveClass(exec);
        return flightRepository.save(f);
    }

    private void createSchedule(Flight flight, LocalDate date, LocalTime arrival, LocalTime departure) {
        FlightSchedule fs = new FlightSchedule();
        fs.setFlight(flight);
        fs.setDateOfTravel(date);
        fs.setArrivalTime(arrival);
        fs.setDepartureTime(departure);
        scheduleRepository.save(fs);
    }
}
