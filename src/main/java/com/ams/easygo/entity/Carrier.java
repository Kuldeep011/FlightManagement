package com.ams.easygo.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(
    name = "carriers",
    indexes = {
        @Index(name = "idx_carriers_name", columnList = "carrier_name", unique = true)
    }
)
public class Carrier {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "carrier_id")
    private Long carrierId;

    @Column(name = "carrier_name", nullable = false, unique = true, length = 100)
    private String carrierName;

    @Column(name = "discount_thirty_days", nullable = false)
    private double discountPercentageThirtyDaysAdvanceBooking;

    @Column(name = "discount_sixty_days", nullable = false)
    private double discountPercentageSixtyDaysAdvanceBooking;

    @Column(name = "discount_ninety_days", nullable = false)
    private double discountPercentageNinetyDaysAdvanceBooking;

    @Column(name = "bulk_booking_discount", nullable = false)
    private double bulkBookingDiscount;

    @Column(name = "refund_two_days_before", nullable = false)
    private double refundPercentageForTicketCancellation2DaysBeforeTravelDate;

    @Column(name = "refund_ten_days_before", nullable = false)
    private double refundPercentageForTicketCancellation10DaysBeforeTravelDate;

    @Column(name = "refund_twenty_days_or_more_before", nullable = false)
    private double refundPercentageForTicketCancellation20DaysOrMoreBeforeTravelDate;

    @Column(name = "silver_user_discount", nullable = false)
    private double silverUserDiscount;

    @Column(name = "gold_user_discount", nullable = false)
    private double goldUserDiscount;

    @Column(name = "platinum_user_discount", nullable = false)
    private double platinumUserDiscount;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public Carrier() {}

    public Long getCarrierId() { return carrierId; }
    public void setCarrierId(Long carrierId) { this.carrierId = carrierId; }

    public String getCarrierName() { return carrierName; }
    public void setCarrierName(String carrierName) { this.carrierName = carrierName; }

    public double getDiscountPercentageThirtyDaysAdvanceBooking() {
        return discountPercentageThirtyDaysAdvanceBooking;
    }
    public void setDiscountPercentageThirtyDaysAdvanceBooking(double v) {
        this.discountPercentageThirtyDaysAdvanceBooking = v;
    }

    public double getDiscountPercentageSixtyDaysAdvanceBooking() {
        return discountPercentageSixtyDaysAdvanceBooking;
    }
    public void setDiscountPercentageSixtyDaysAdvanceBooking(double v) {
        this.discountPercentageSixtyDaysAdvanceBooking = v;
    }

    public double getDiscountPercentageNinetyDaysAdvanceBooking() {
        return discountPercentageNinetyDaysAdvanceBooking;
    }
    public void setDiscountPercentageNinetyDaysAdvanceBooking(double v) {
        this.discountPercentageNinetyDaysAdvanceBooking = v;
    }

    public double getBulkBookingDiscount() { return bulkBookingDiscount; }
    public void setBulkBookingDiscount(double bulkBookingDiscount) { this.bulkBookingDiscount = bulkBookingDiscount; }

    public double getRefundPercentageForTicketCancellation2DaysBeforeTravelDate() {
        return refundPercentageForTicketCancellation2DaysBeforeTravelDate;
    }
    public void setRefundPercentageForTicketCancellation2DaysBeforeTravelDate(double v) {
        this.refundPercentageForTicketCancellation2DaysBeforeTravelDate = v;
    }

    public double getRefundPercentageForTicketCancellation10DaysBeforeTravelDate() {
        return refundPercentageForTicketCancellation10DaysBeforeTravelDate;
    }
    public void setRefundPercentageForTicketCancellation10DaysBeforeTravelDate(double v) {
        this.refundPercentageForTicketCancellation10DaysBeforeTravelDate = v;
    }

    public double getRefundPercentageForTicketCancellation20DaysOrMoreBeforeTravelDate() {
        return refundPercentageForTicketCancellation20DaysOrMoreBeforeTravelDate;
    }
    public void setRefundPercentageForTicketCancellation20DaysOrMoreBeforeTravelDate(double v) {
        this.refundPercentageForTicketCancellation20DaysOrMoreBeforeTravelDate = v;
    }

    public double getSilverUserDiscount() { return silverUserDiscount; }
    public void setSilverUserDiscount(double silverUserDiscount) { this.silverUserDiscount = silverUserDiscount; }

    public double getGoldUserDiscount() { return goldUserDiscount; }
    public void setGoldUserDiscount(double goldUserDiscount) { this.goldUserDiscount = goldUserDiscount; }

    public double getPlatinumUserDiscount() { return platinumUserDiscount; }
    public void setPlatinumUserDiscount(double platinumUserDiscount) { this.platinumUserDiscount = platinumUserDiscount; }

    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
