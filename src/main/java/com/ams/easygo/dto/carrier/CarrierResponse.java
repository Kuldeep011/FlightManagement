package com.ams.easygo.dto.carrier;

import com.ams.easygo.entity.Carrier;

public record CarrierResponse(
    Long carrierId,
    String carrierName,
    double discountPercentageThirtyDaysAdvanceBooking,
    double discountPercentageSixtyDaysAdvanceBooking,
    double discountPercentageNinetyDaysAdvanceBooking,
    double bulkBookingDiscount,
    double refundPercentageForTicketCancellation2DaysBeforeTravelDate,
    double refundPercentageForTicketCancellation10DaysBeforeTravelDate,
    double refundPercentageForTicketCancellation20DaysOrMoreBeforeTravelDate,
    double silverUserDiscount,
    double goldUserDiscount,
    double platinumUserDiscount
) {
    public static CarrierResponse from(Carrier c) {
        return new CarrierResponse(
            c.getCarrierId(),
            c.getCarrierName(),
            c.getDiscountPercentageThirtyDaysAdvanceBooking(),
            c.getDiscountPercentageSixtyDaysAdvanceBooking(),
            c.getDiscountPercentageNinetyDaysAdvanceBooking(),
            c.getBulkBookingDiscount(),
            c.getRefundPercentageForTicketCancellation2DaysBeforeTravelDate(),
            c.getRefundPercentageForTicketCancellation10DaysBeforeTravelDate(),
            c.getRefundPercentageForTicketCancellation20DaysOrMoreBeforeTravelDate(),
            c.getSilverUserDiscount(),
            c.getGoldUserDiscount(),
            c.getPlatinumUserDiscount()
        );
    }
}
