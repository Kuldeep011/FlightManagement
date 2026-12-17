package com.ams.easygo.dto.carrier;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CarrierRequest(
    @NotBlank(message = "Carrier name is required")
    @Size(max = 100, message = "Carrier name must not exceed 100 characters")
    String carrierName,

    @DecimalMin("0.0") @DecimalMax("100.0")
    double discountPercentageThirtyDaysAdvanceBooking,

    @DecimalMin("0.0") @DecimalMax("100.0")
    double discountPercentageSixtyDaysAdvanceBooking,

    @DecimalMin("0.0") @DecimalMax("100.0")
    double discountPercentageNinetyDaysAdvanceBooking,

    @DecimalMin("0.0") @DecimalMax("100.0")
    double bulkBookingDiscount,

    @DecimalMin("0.0") @DecimalMax("100.0")
    double refundPercentageForTicketCancellation2DaysBeforeTravelDate,

    @DecimalMin("0.0") @DecimalMax("100.0")
    double refundPercentageForTicketCancellation10DaysBeforeTravelDate,

    @DecimalMin("0.0") @DecimalMax("100.0")
    double refundPercentageForTicketCancellation20DaysOrMoreBeforeTravelDate,

    @DecimalMin("0.0") @DecimalMax("100.0")
    double silverUserDiscount,

    @DecimalMin("0.0") @DecimalMax("100.0")
    double goldUserDiscount,

    @DecimalMin("0.0") @DecimalMax("100.0")
    double platinumUserDiscount
) {}
