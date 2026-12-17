package com.ams.easygo.repository;

import com.ams.easygo.entity.Booking;
import com.ams.easygo.entity.enums.BookingStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    boolean existsByFlightFlightIdAndBookingStatus(Long flightId, BookingStatus status);

    @EntityGraph(attributePaths = {"flight", "flight.carrier", "user"})
    Optional<Booking> findWithDetailsByBookingId(Long bookingId);

    @EntityGraph(attributePaths = {"flight", "flight.carrier", "user"})
    Optional<Booking> findWithDetailsByIdempotencyKey(String idempotencyKey);

    @Modifying
    @Query("UPDATE Booking b SET b.bookingStatus = com.ams.easygo.entity.enums.BookingStatus.TRAVEL_COMPLETED " +
           "WHERE b.bookingStatus = com.ams.easygo.entity.enums.BookingStatus.BOOKED " +
           "AND b.dateOfTravel < :currentDate")
    int markPastBookingsCompleted(@Param("currentDate") LocalDate currentDate);

    @EntityGraph(attributePaths = {"flight", "flight.carrier"})
    @Query("SELECT b FROM Booking b WHERE b.user.userId = :userId " +
           "AND b.bookingStatus = :status AND b.dateOfTravel >= :currentDate")
    Page<Booking> findUpcomingBookings(
            @Param("userId") Long userId,
            @Param("status") BookingStatus status,
            @Param("currentDate") LocalDate currentDate,
            Pageable pageable);

    @EntityGraph(attributePaths = {"flight", "flight.carrier"})
    @Query("SELECT b FROM Booking b WHERE b.user.userId = :userId " +
           "AND (b.bookingStatus = com.ams.easygo.entity.enums.BookingStatus.TRAVEL_COMPLETED " +
           "OR (b.bookingStatus = com.ams.easygo.entity.enums.BookingStatus.BOOKED AND b.dateOfTravel < :currentDate))")
    Page<Booking> findCompletedBookings(
            @Param("userId") Long userId,
            @Param("currentDate") LocalDate currentDate,
            Pageable pageable);

    @EntityGraph(attributePaths = {"flight", "flight.carrier"})
    Page<Booking> findByUserUserIdAndBookingStatus(
            Long userId,
            BookingStatus bookingStatus,
            Pageable pageable);

    List<Booking> findByFlightFlightIdAndDateOfTravelAndBookingStatus(
            Long flightId,
            LocalDate dateOfTravel,
            BookingStatus bookingStatus);
}
