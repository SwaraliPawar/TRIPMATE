package com.tripmate.model;

public class Customization {
    private int customId;
    private int bookingId;
    private String addedPlaces;
    private double adjustedBudget;
    private double discountApplied;

    public int getCustomId() { return customId; }
    public void setCustomId(int customId) { this.customId = customId; }
    public int getBookingId() { return bookingId; }
    public void setBookingId(int bookingId) { this.bookingId = bookingId; }
    public String getAddedPlaces() { return addedPlaces; }
    public void setAddedPlaces(String addedPlaces) { this.addedPlaces = addedPlaces; }
    public double getAdjustedBudget() { return adjustedBudget; }
    public void setAdjustedBudget(double adjustedBudget) { this.adjustedBudget = adjustedBudget; }
    public double getDiscountApplied() { return discountApplied; }
    public void setDiscountApplied(double discountApplied) { this.discountApplied = discountApplied; }
}
