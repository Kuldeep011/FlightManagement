package com.ams.easygo.admin.bean;

public class FlightScheduleResponse {
    private double totalRefund;
    private double compensation;
    private double totalLoss;

    // Constructor
    public FlightScheduleResponse(double totalRefund, double compensation, double totalLoss) {
        this.totalRefund = totalRefund;
        this.compensation = compensation;
        this.totalLoss = totalLoss;
    }

    // Getters and Setters
    public double getTotalRefund() {
        return totalRefund;
    }

    public void setTotalRefund(double totalRefund) {
        this.totalRefund = totalRefund;
    }

    public double getCompensation() {
        return compensation;
    }

    public void setCompensation(double compensation) {
        this.compensation = compensation;
    }

    public double getTotalLoss() {
        return totalLoss;
    }

    public void setTotalLoss(double totalLoss) {
        this.totalLoss = totalLoss;
    }

	
}