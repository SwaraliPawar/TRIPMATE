package com.tripmate.model;

import java.sql.Date;

public class Booking {
    private int bookingId;
    private int userId;
    private int pkgId;
    private String tripType;
    private Date travelDate;
    private int peopleCount;
    private double totalAmount;
    private String status;
    private String groupSplitDetails;

    public int getBookingId() { return bookingId; }
    public void setBookingId(int bookingId) { this.bookingId = bookingId; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public int getPkgId() { return pkgId; }
    public void setPkgId(int pkgId) { this.pkgId = pkgId; }
    public String getTripType() { return tripType; }
    public void setTripType(String tripType) { this.tripType = tripType; }
    public Date getTravelDate() { return travelDate; }
    public void setTravelDate(Date travelDate) { this.travelDate = travelDate; }
    public int getPeopleCount() { return peopleCount; }
    public void setPeopleCount(int peopleCount) { this.peopleCount = peopleCount; }
    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getGroupSplitDetails() { return groupSplitDetails; }
    public void setGroupSplitDetails(String groupSplitDetails) { this.groupSplitDetails = groupSplitDetails; }
}
