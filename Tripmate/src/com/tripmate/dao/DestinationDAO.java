package com.tripmate.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import com.tripmate.model.Destination;
import com.tripmate.util.DBConnection;

public class DestinationDAO {
    private static final String RAJASTHAN_IMG = "https://images.unsplash.com/photo-1477587458883-47145ed94245?auto=format&fit=crop&w=1200&q=80";
    private static final String SINGAPORE_IMG = "https://images.unsplash.com/photo-1525625293386-3f8f99389edd?auto=format&fit=crop&w=1200&q=80";
    private static final String ITALY_IMG = "https://images.unsplash.com/photo-1523906834658-6e24ef2386f9?auto=format&fit=crop&w=1200&q=80";

    public List<Destination> getAll() {
        List<Destination> list = new ArrayList<Destination>();
        String sql = "SELECT dest_id,name,country,climate,best_season,image_url FROM destinations ORDER BY dest_id";
        try (Connection con = DBConnection.getConnection()) {
            if (con != null) {
                try (PreparedStatement ps = con.prepareStatement(sql);
                     ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Destination d = new Destination();
                        d.setDestId(rs.getInt("dest_id"));
                        d.setName(rs.getString("name"));
                        d.setCountry(rs.getString("country"));
                        d.setClimate(rs.getString("climate"));
                        d.setBestSeason(rs.getString("best_season"));
                        d.setImageUrl(rs.getString("image_url"));
                        list.add(d);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (list.isEmpty()) {
            list = getFallbackDestinations();
        }
        normalizeAndEnsureFeaturedDestinations(list);
        return list;
    }

    public Destination getById(int id) {
        String sql = "SELECT dest_id,name,country,climate,best_season,image_url FROM destinations WHERE dest_id=?";
        try (Connection con = DBConnection.getConnection()) {
            if (con != null) {
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setInt(1, id);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            Destination d = new Destination();
                            d.setDestId(rs.getInt("dest_id"));
                            d.setName(rs.getString("name"));
                            d.setCountry(rs.getString("country"));
                            d.setClimate(rs.getString("climate"));
                            d.setBestSeason(rs.getString("best_season"));
                            d.setImageUrl(rs.getString("image_url"));
                            return d;
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        for (Destination d : getFallbackDestinations()) {
            if (d.getDestId() == id) return d;
        }
        return null;
    }

    private List<Destination> getFallbackDestinations() {
        List<Destination> list = new ArrayList<Destination>();
        list.add(make(1, "Goa", "India", "Tropical", "Winter", "https://images.unsplash.com/photo-1518509562904-e7ef99cdcc86?auto=format&fit=crop&w=1200&q=80"));
        list.add(make(2, "Manali", "India", "Cold", "Summer", "https://images.unsplash.com/photo-1626621341517-bbf3d9990a23?auto=format&fit=crop&w=1200&q=80"));
        list.add(make(3, "Kerala", "India", "Humid", "Monsoon", "https://images.unsplash.com/photo-1602216056096-3b40cc0c9944?auto=format&fit=crop&w=1200&q=80"));
        list.add(make(4, "Dubai", "UAE", "Hot-Arid", "Winter", "https://images.unsplash.com/photo-1512453979798-5ea266f8880c?auto=format&fit=crop&w=1200&q=80"));
        list.add(make(5, "Bali", "Indonesia", "Tropical", "Spring", "https://images.unsplash.com/photo-1537996194471-e657df975ab4?auto=format&fit=crop&w=1200&q=80"));
        list.add(make(6, "Paris", "France", "Mild", "Spring", "https://images.unsplash.com/photo-1431274172761-fca41d930114?auto=format&fit=crop&w=1200&q=80"));
        list.add(make(7, "Rajasthan", "India", "Dry", "Winter", RAJASTHAN_IMG));
        list.add(make(8, "Singapore", "Singapore", "Tropical", "All Season", SINGAPORE_IMG));
        list.add(make(9, "Italy", "Italy", "Mediterranean", "Spring", ITALY_IMG));
        list.add(make(10, "Tokyo", "Japan", "Temperate", "Spring", "https://images.unsplash.com/photo-1540959733332-eab4deabeeaf?auto=format&fit=crop&w=1200&q=80"));
        return list;
    }

    private Destination make(int id, String name, String country, String climate, String season, String image) {
        Destination d = new Destination();
        d.setDestId(id);
        d.setName(name);
        d.setCountry(country);
        d.setClimate(climate);
        d.setBestSeason(season);
        d.setImageUrl(image);
        return d;
    }

    private void normalizeAndEnsureFeaturedDestinations(List<Destination> list) {
        if (list == null) return;
        boolean hasRajasthan = false;
        boolean hasSingapore = false;
        boolean hasItaly = false;
        for (Destination d : list) {
            if (d == null || d.getName() == null) continue;
            String name = d.getName().toLowerCase();
            if (name.contains("udaipur")) {
                d.setName("Rajasthan");
                d.setCountry("India");
                d.setClimate("Dry");
                d.setBestSeason("Winter");
                d.setImageUrl(RAJASTHAN_IMG);
                hasRajasthan = true;
                continue;
            }
            if (name.contains("rajasthan")) {
                d.setImageUrl(RAJASTHAN_IMG);
                hasRajasthan = true;
            } else if (name.contains("singapore")) {
                d.setImageUrl(SINGAPORE_IMG);
                hasSingapore = true;
            } else if (name.contains("italy")) {
                d.setImageUrl(ITALY_IMG);
                hasItaly = true;
            }
        }
        if (!hasRajasthan) list.add(make(9, "Rajasthan", "India", "Dry", "Winter", RAJASTHAN_IMG));
        if (!hasSingapore) list.add(make(10, "Singapore", "Singapore", "Tropical", "All Season", SINGAPORE_IMG));
        if (!hasItaly) list.add(make(11, "Italy", "Italy", "Mediterranean", "Spring", ITALY_IMG));
    }
}
