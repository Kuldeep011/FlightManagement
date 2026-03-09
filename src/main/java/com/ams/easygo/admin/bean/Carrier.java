package com.ams.easygo.admin.bean;

public class Carrier {
	private int carrierId;
	private String CarrierName;
	private double DiscountPercentageThirtyDaysAdvanceBooking;
	private double DiscountPercentageSixtyDaysAdvanceBooking;
	private double DiscountPercentageNinetyDaysAdvanceBooking;
	private double BulkBookingDiscount;
	private double RefundPercentageForTicketCancellation2DaysBeforeTravelDate;
	private double RefundPercentageForTicketCancellation10DaysBeforeTravelDate;
	private double RefundPercentageForTicketCancellation20DaysOrMoreBeforeTravelDate;
	private double SilverUserDiscount;
	private double GoldUserDiscount;
	private double PlatinumUserDiscount;
	
	public Carrier(int carrierId,String carrierName, double discountPercentageThirtyDaysAdvanceBooking,
			double discountPercentageSixtyDaysAdvanceBooking, double DiscountPercentageNinetyDaysAdvanceBooking,
			double bulkBookingDiscount, double refundPercentageForTicketCancellation2DaysBeforeTravelDate,
			double refundPercentageForTicketCancellation10DaysBeforeTravelDate,
			double refundPercentageForTicketCancellation20DaysOrMoreBeforeTravelDate, double silverUserDiscount,
			double goldUserDiscount, double platinumUserDiscount) {
		super();
		this.carrierId = carrierId;
		this.CarrierName = carrierName;
		this.DiscountPercentageThirtyDaysAdvanceBooking = discountPercentageThirtyDaysAdvanceBooking;
		this.DiscountPercentageSixtyDaysAdvanceBooking = discountPercentageSixtyDaysAdvanceBooking;
		this.DiscountPercentageNinetyDaysAdvanceBooking = DiscountPercentageNinetyDaysAdvanceBooking;
		this.BulkBookingDiscount = bulkBookingDiscount;
		this.RefundPercentageForTicketCancellation2DaysBeforeTravelDate = refundPercentageForTicketCancellation2DaysBeforeTravelDate;
		this.RefundPercentageForTicketCancellation10DaysBeforeTravelDate = refundPercentageForTicketCancellation10DaysBeforeTravelDate;
		this.RefundPercentageForTicketCancellation20DaysOrMoreBeforeTravelDate = refundPercentageForTicketCancellation20DaysOrMoreBeforeTravelDate;
		this.SilverUserDiscount = silverUserDiscount;
		this.GoldUserDiscount = goldUserDiscount;
		this.PlatinumUserDiscount = platinumUserDiscount;
	}
	
	public Carrier() {
		
	}
	
	public int getCarrierId() {
		return carrierId;
	}
	public void setCarrierId(int carrierId) {
		this.carrierId = carrierId;
	}
	
	public String getCarrierName() {
		return CarrierName;
	}
	public void setCarrierName(String carrierName) {
		CarrierName = carrierName;
	}
	public double getDiscountPercentageThirtyDaysAdvanceBooking() {
		return DiscountPercentageThirtyDaysAdvanceBooking;
	}
	public void setDiscountPercentageThirtyDaysAdvanceBooking(double discountPercentageThirtyDaysAdvanceBooking) {
		this.DiscountPercentageThirtyDaysAdvanceBooking = discountPercentageThirtyDaysAdvanceBooking;
	}
	public double getDiscountPercentageSixtyDaysAdvanceBooking() {
		return DiscountPercentageSixtyDaysAdvanceBooking;
	}
	public void setDiscountPercentageSixtyDaysAdvanceBooking(double discountPercentageSixtyDaysAdvanceBooking) {
		this.DiscountPercentageSixtyDaysAdvanceBooking = discountPercentageSixtyDaysAdvanceBooking;
	}
	public double getDiscountPercentageNinetyDaysAdvanceBooking() {
		return DiscountPercentageNinetyDaysAdvanceBooking;
	}
	public void setDiscountPercentageNinetyDaysAdvanceBooking(double DiscountPercentageNinetyDaysAdvanceBooking) {
		this.DiscountPercentageNinetyDaysAdvanceBooking = DiscountPercentageNinetyDaysAdvanceBooking;
	}
	public double getBulkBookingDiscount() {
		return BulkBookingDiscount;
	}
	public void setBulkBookingDiscount(double bulkBookingDiscount) {
		this.BulkBookingDiscount = bulkBookingDiscount;
	}
	public double getRefundPercentageForTicketCancellation2DaysBeforeTravelDate() {
		return RefundPercentageForTicketCancellation2DaysBeforeTravelDate;
	}
	public void setRefundPercentageForTicketCancellation2DaysBeforeTravelDate(
			double refundPercentageForTicketCancellation2DaysBeforeTravelDate) {
		this.RefundPercentageForTicketCancellation2DaysBeforeTravelDate = refundPercentageForTicketCancellation2DaysBeforeTravelDate;
	}
	public double getRefundPercentageForTicketCancellation10DaysBeforeTravelDate() {
		return RefundPercentageForTicketCancellation10DaysBeforeTravelDate;
	}
	public void setRefundPercentageForTicketCancellation10DaysBeforeTravelDate(
			double refundPercentageForTicketCancellation10DaysBeforeTravelDate) {
		RefundPercentageForTicketCancellation10DaysBeforeTravelDate = refundPercentageForTicketCancellation10DaysBeforeTravelDate;
	}
	public double getRefundPercentageForTicketCancellation20DaysOrMoreBeforeTravelDate() {
		return RefundPercentageForTicketCancellation20DaysOrMoreBeforeTravelDate;
	}
	public void setRefundPercentageForTicketCancellation20DaysOrMoreBeforeTravelDate(
			double refundPercentageForTicketCancellation20DaysOrMoreBeforeTravelDate) {
		RefundPercentageForTicketCancellation20DaysOrMoreBeforeTravelDate = refundPercentageForTicketCancellation20DaysOrMoreBeforeTravelDate;
	}
	public double getSilverUserDiscount() {
		return SilverUserDiscount;
	}
	public void setSilverUserDiscount(double silverUserDiscount) {
		SilverUserDiscount = silverUserDiscount;
	}
	public double getGoldUserDiscount() {
		return GoldUserDiscount;
	}
	public void setGoldUserDiscount(double goldUserDiscount) {
		GoldUserDiscount = goldUserDiscount;
	}
	public double getPlatinumUserDiscount() {
		return PlatinumUserDiscount;
	}
	public void setPlatinumUserDiscount(double platinumUserDiscount) {
		PlatinumUserDiscount = platinumUserDiscount;
	}
	
	public String toString() {
		return "Carrier [carrierId="+carrierId+", CarrierName="+CarrierName+", DiscountPercentageThirtyDaysAdvanceBooking="+DiscountPercentageThirtyDaysAdvanceBooking+", DiscountPercentageSixtyDaysAdvanceBooking="+DiscountPercentageSixtyDaysAdvanceBooking+", DiscountPercentageNinetyDaysAdvanceBooking="+DiscountPercentageNinetyDaysAdvanceBooking+", BulkBookingDiscount="+BulkBookingDiscount+", RefundPercentageForTicketCancellation2DaysBeforeTravelDate="+RefundPercentageForTicketCancellation2DaysBeforeTravelDate+", RefundPercentageForTicketCancellation10DaysBeforeTravelDate="+RefundPercentageForTicketCancellation10DaysBeforeTravelDate+", RefundPercentageForTicketCancellation20DaysOrMoreBeforeTravelDate="+RefundPercentageForTicketCancellation20DaysOrMoreBeforeTravelDate+", SilverUserDiscount="+SilverUserDiscount+", GoldUserDiscount="+GoldUserDiscount+", PlatinumUserDiscount="+PlatinumUserDiscount+"]";
	}
	
}
