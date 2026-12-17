package com.ams.easygo.dto.schedule;

public record ScheduleCancellationLossResponse(
    double totalRefund,
    double compensation,
    double totalLoss
) {}
