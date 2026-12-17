package com.ams.easygo.dto.booking;

import com.ams.easygo.entity.enums.BookingStatus;

public record BookingCancellationResponse(
    Long bookingId,
    BookingStatus bookingStatus,
    double originalAmount,
    double refundAmount
) {}
