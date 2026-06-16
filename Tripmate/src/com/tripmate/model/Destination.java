package com.tripmate.model;

public class Destination {
    private int destId;
    private String name;
    private String country;
    private String climate;
    private String bestSeason;
    private String imageUrl;

    public int getDestId() { return destId; }
    public void setDestId(int destId) { this.destId = destId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }
    public String getClimate() { return climate; }
    public void setClimate(String climate) { this.climate = climate; }
    public String getBestSeason() { return bestSeason; }
    public void setBestSeason(String bestSeason) { this.bestSeason = bestSeason; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
}
