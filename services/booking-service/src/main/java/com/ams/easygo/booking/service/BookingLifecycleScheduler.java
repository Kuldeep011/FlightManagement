package com.ams.easygo.booking.service;

import com.ams.easygo.booking.repository.BookingRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Component
public class BookingLifecycleScheduler {

    private static final Logger log = LoggerFactory.getLogger(BookingLifecycleScheduler.class);
    private final BookingRepository bookingRepository;

    public BookingLifecycleScheduler(BookingRepository bookingRepository) {
        this.bookingRepository = bookingRepository;
    }

    @Scheduled(cron = "0 0 * * * *")
    @Transactional
    public void completePastBookings() {
        int updated = bookingRepository.markPastBookingsCompleted(LocalDate.now());
        if (updated > 0) {
            log.info("Marked {} past BOOKED reservations as TRAVEL_COMPLETED", updated);
        }
    }
}
