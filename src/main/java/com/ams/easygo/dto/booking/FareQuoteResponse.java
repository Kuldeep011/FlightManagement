package com.ams.easygo.dto.booking;

import java.util.List;

public record FareQuoteResponse(
    double baseFarePerSeat,
    double classMultiplier,
    double grossTotal,
    double totalDiscountAmount,
    double finalTotalAmount,
    List<String> appliedDiscounts
) {}
