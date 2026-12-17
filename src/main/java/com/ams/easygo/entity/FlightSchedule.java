package com.ams.easygo.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(
    name = "flight_schedules",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_schedule_flight_date", columnNames = {"flight_id", "date_of_travel"})
    },
    indexes = {
        @Index(name = "idx_schedule_date", columnList = "date_of_travel"),
        @Index(name = "idx_schedule_flight_date", columnList = "flight_id, date_of_travel")
    }
)
public class FlightSchedule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "flight_schedule_id")
    private Long flightScheduleId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "flight_id", nullable = false)
    private Flight flight;

    @Column(name = "date_of_travel", nullable = false)
    private LocalDate dateOfTravel;

    @Column(name = "arrival_time", nullable = false)
    private LocalTime arrivalTime;

    @Column(name = "departure_time", nullable = false)
    private LocalTime departureTime;

    @Column(name = "business_class_booked_count", nullable = false)
    private int businessClassBookedCount = 0;

    @Column(name = "economy_class_booked_count", nullable = false)
    private int economyClassBookedCount = 0;

    @Column(name = "executive_class_booked_count", nullable = false)
    private int executiveClassBookedCount = 0;

    @Version
    private Long version;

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

    public FlightSchedule() {}

    public Long getFlightScheduleId() { return flightScheduleId; }
    public void setFlightScheduleId(Long flightScheduleId) { this.flightScheduleId = flightScheduleId; }

    public Flight getFlight() { return flight; }
    public void setFlight(Flight flight) { this.flight = flight; }

    public LocalDate getDateOfTravel() { return dateOfTravel; }
    public void setDateOfTravel(LocalDate dateOfTravel) { this.dateOfTravel = dateOfTravel; }

    public LocalTime getArrivalTime() { return arrivalTime; }
    public void setArrivalTime(LocalTime arrivalTime) { this.arrivalTime = arrivalTime; }

    public LocalTime getDepartureTime() { return departureTime; }
    public void setDepartureTime(LocalTime departureTime) { this.departureTime = departureTime; }

    public int getBusinessClassBookedCount() { return businessClassBookedCount; }
    public void setBusinessClassBookedCount(int businessClassBookedCount) {
        this.businessClassBookedCount = businessClassBookedCount;
    }

    public int getEconomyClassBookedCount() { return economyClassBookedCount; }
    public void setEconomyClassBookedCount(int economyClassBookedCount) {
        this.economyClassBookedCount = economyClassBookedCount;
    }

    public int getExecutiveClassBookedCount() { return executiveClassBookedCount; }
    public void setExecutiveClassBookedCount(int executiveClassBookedCount) {
        this.executiveClassBookedCount = executiveClassBookedCount;
    }

    public Long getVersion() { return version; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
