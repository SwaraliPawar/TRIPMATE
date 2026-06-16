package com.tripmate.model;

public class PackageModel {
    private int pkgId;
    private int destId;
    private String destinationName;
    private String name;
    private String type;
    private double basePrice;
    private int durationDays;
    private String highlights;
    private String transportIncluded;
    private String description;

    public int getPkgId() { return pkgId; }
    public void setPkgId(int pkgId) { this.pkgId = pkgId; }
    public int getDestId() { return destId; }
    public void setDestId(int destId) { this.destId = destId; }
    public String getDestinationName() { return destinationName; }
    public void setDestinationName(String destinationName) { this.destinationName = destinationName; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public double getBasePrice() { return basePrice; }
    public void setBasePrice(double basePrice) { this.basePrice = basePrice; }
    public int getDurationDays() { return durationDays; }
    public void setDurationDays(int durationDays) { this.durationDays = durationDays; }
    public String getHighlights() { return highlights; }
    public void setHighlights(String highlights) { this.highlights = highlights; }
    public String getTransportIncluded() { return transportIncluded; }
    public void setTransportIncluded(String transportIncluded) { this.transportIncluded = transportIncluded; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
