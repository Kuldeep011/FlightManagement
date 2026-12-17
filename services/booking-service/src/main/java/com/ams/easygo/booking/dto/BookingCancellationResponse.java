package com.ams.easygo.booking.dto;

import com.ams.easygo.booking.entity.enums.BookingStatus;

public record BookingCancellationResponse(
    Long bookingId, BookingStatus bookingStatus, double originalAmount, double refundAmount
) {}
