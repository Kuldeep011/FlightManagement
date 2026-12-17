package com.ams.easygo.booking.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class EmailNotificationService {

    private static final Logger log = LoggerFactory.getLogger(EmailNotificationService.class);

    @Async
    public void sendBookingConfirmation(String email, Long bookingId, String flightName, double amount) {
        log.info("[ASYNC NOTIFICATION] Booking confirmation to {} bookingId={} flight={} amount={}",
                email, bookingId, flightName, amount);
    }

    @Async
    public void sendBookingCancellation(String email, Long bookingId, double refundAmount) {
        log.info("[ASYNC NOTIFICATION] Cancellation notice to {} bookingId={} refund={}",
                email, bookingId, refundAmount);
    }
}
