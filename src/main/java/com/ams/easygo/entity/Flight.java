package com.ams.easygo.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(
    name = "flights",
    indexes = {
        @Index(name = "idx_flights_carrier_id", columnList = "carrier_id"),
        @Index(name = "idx_flights_route", columnList = "origin, destination")
    }
)
public class Flight {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "flight_id")
    private Long flightId;

    @Column(name = "flight_name", nullable = false, length = 100)
    private String flightName;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "carrier_id", nullable = false)
    private Carrier carrier;

    @Column(name = "origin", nullable = false, length = 100)
    private String origin;

    @Column(name = "destination", nullable = false, length = 100)
    private String destination;

    @Column(name = "air_fare", nullable = false)
    private double airFare;

    @Column(name = "seat_capacity_economy", nullable = false)
    private int seatCapacityEconomyClass;

    @Column(name = "seat_capacity_business", nullable = false)
    private int seatCapacityBusinessClass;

    @Column(name = "seat_capacity_executive", nullable = false)
    private int seatCapacityExecutiveClass;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public Flight() {}

    public Long getFlightId() { return flightId; }
    public void setFlightId(Long flightId) { this.flightId = flightId; }

    public String getFlightName() { return flightName; }
    public void setFlightName(String flightName) { this.flightName = flightName; }

    public Carrier getCarrier() { return carrier; }
    public void setCarrier(Carrier carrier) { this.carrier = carrier; }

    public String getOrigin() { return origin; }
    public void setOrigin(String origin) { this.origin = origin; }

    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }

    public double getAirFare() { return airFare; }
    public void setAirFare(double airFare) { this.airFare = airFare; }

    public int getSeatCapacityEconomyClass() { return seatCapacityEconomyClass; }
    public void setSeatCapacityEconomyClass(int seatCapacityEconomyClass) {
        this.seatCapacityEconomyClass = seatCapacityEconomyClass;
    }

    public int getSeatCapacityBusinessClass() { return seatCapacityBusinessClass; }
    public void setSeatCapacityBusinessClass(int seatCapacityBusinessClass) {
        this.seatCapacityBusinessClass = seatCapacityBusinessClass;
    }

    public int getSeatCapacityExecutiveClass() { return seatCapacityExecutiveClass; }
    public void setSeatCapacityExecutiveClass(int seatCapacityExecutiveClass) {
        this.seatCapacityExecutiveClass = seatCapacityExecutiveClass;
    }

    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
