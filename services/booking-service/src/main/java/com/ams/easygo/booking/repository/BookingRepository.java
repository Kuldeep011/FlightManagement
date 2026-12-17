package com.ams.easygo.booking.repository;

import com.ams.easygo.booking.entity.Booking;
import com.ams.easygo.booking.entity.enums.BookingStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    Optional<Booking> findByIdempotencyKey(String idempotencyKey);

    @Query("SELECT b FROM Booking b WHERE b.userId = :userId " +
           "AND b.bookingStatus = :status AND b.dateOfTravel >= :currentDate")
    Page<Booking> findUpcomingBookings(
            @Param("userId") Long userId,
            @Param("status") BookingStatus status,
            @Param("currentDate") LocalDate currentDate,
            Pageable pageable);

    @Query("SELECT b FROM Booking b WHERE b.userId = :userId " +
           "AND (b.bookingStatus = com.ams.easygo.booking.entity.enums.BookingStatus.TRAVEL_COMPLETED " +
           "OR (b.bookingStatus = com.ams.easygo.booking.entity.enums.BookingStatus.BOOKED AND b.dateOfTravel < :currentDate))")
    Page<Booking> findCompletedBookings(
            @Param("userId") Long userId,
            @Param("currentDate") LocalDate currentDate,
            Pageable pageable);

    Page<Booking> findByUserIdAndBookingStatus(Long userId, BookingStatus status, Pageable pageable);

    @Modifying
    @Query("UPDATE Booking b SET b.bookingStatus = com.ams.easygo.booking.entity.enums.BookingStatus.TRAVEL_COMPLETED " +
           "WHERE b.bookingStatus = com.ams.easygo.booking.entity.enums.BookingStatus.BOOKED " +
           "AND b.dateOfTravel < :currentDate")
    int markPastBookingsCompleted(@Param("currentDate") LocalDate currentDate);
}
