package com.tripmate.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import com.tripmate.model.PackageModel;
import com.tripmate.util.DBConnection;

public class PackageDAO {

    public PackageModel getById(int pkgId) {
        String sql = "SELECT p.pkg_id,p.dest_id,p.name,p.type,p.base_price,p.duration_days,p.highlights,p.transport_included,p.description,d.name AS dname "
                + "FROM packages p JOIN destinations d ON d.dest_id=p.dest_id WHERE p.pkg_id=?";
        try (Connection con = DBConnection.getConnection()) {
            if (con != null) {
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setInt(1, pkgId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            return map(rs);
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        for (PackageModel p : getFallbackPackages()) {
            if (p.getPkgId() == pkgId) return p;
        }
        return null;
    }

    public List<PackageModel> getFeatured(int limit) {
        List<PackageModel> list = new ArrayList<PackageModel>();
        String sql = "SELECT * FROM (SELECT p.pkg_id,p.dest_id,p.name,p.type,p.base_price,p.duration_days,p.highlights,p.transport_included,p.description,d.name AS dname "
                + "FROM packages p JOIN destinations d ON d.dest_id=p.dest_id ORDER BY p.base_price) WHERE ROWNUM <= ?";
        try (Connection con = DBConnection.getConnection()) {
            if (con != null) {
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setInt(1, limit);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            list.add(map(rs));
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (list.isEmpty()) {
            List<PackageModel> fb = getFallbackPackages();
            for (int i = 0; i < fb.size() && i < limit; i++) {
                list.add(fb.get(i));
            }
        }
        return list;
    }

    public List<PackageModel> filter(Integer destId, String type, Double minBudget, Double maxBudget, String season, String climate) {
        List<PackageModel> list = new ArrayList<PackageModel>();
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT p.pkg_id,p.dest_id,p.name,p.type,p.base_price,p.duration_days,p.highlights,p.transport_included,p.description,d.name AS dname ");
        sql.append("FROM packages p JOIN destinations d ON d.dest_id=p.dest_id WHERE 1=1 ");
        List<Object> params = new ArrayList<Object>();

        if (destId != null && destId > 0) {
            sql.append("AND p.dest_id=? ");
            params.add(destId);
        }
        if (type != null && !type.trim().isEmpty()) {
            sql.append("AND UPPER(p.type)=UPPER(?) ");
            params.add(type.trim());
        }
        if (minBudget != null) {
            sql.append("AND p.base_price>=? ");
            params.add(minBudget);
        }
        if (maxBudget != null) {
            sql.append("AND p.base_price<=? ");
            params.add(maxBudget);
        }
        if (season != null && !season.trim().isEmpty()) {
            sql.append("AND UPPER(d.best_season)=UPPER(?) ");
            params.add(season.trim());
        }
        if (climate != null && !climate.trim().isEmpty()) {
            sql.append("AND UPPER(d.climate)=UPPER(?) ");
            params.add(climate.trim());
        }

        sql.append("ORDER BY p.base_price");

        try (Connection con = DBConnection.getConnection()) {
            if (con != null) {
                try (PreparedStatement ps = con.prepareStatement(sql.toString())) {
                    for (int i = 0; i < params.size(); i++) {
                        Object o = params.get(i);
                        if (o instanceof Integer) ps.setInt(i + 1, ((Integer) o).intValue());
                        else if (o instanceof Double) ps.setDouble(i + 1, ((Double) o).doubleValue());
                        else ps.setString(i + 1, String.valueOf(o));
                    }
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            list.add(map(rs));
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (list.isEmpty()) {
            list = filterFallback(destId, type, minBudget, maxBudget, season, climate);
        }
        return list;
    }

    private PackageModel map(ResultSet rs) throws Exception {
        PackageModel p = new PackageModel();
        p.setPkgId(rs.getInt("pkg_id"));
        p.setDestId(rs.getInt("dest_id"));
        p.setName(rs.getString("name"));
        p.setType(rs.getString("type"));
        p.setBasePrice(rs.getDouble("base_price"));
        p.setDurationDays(rs.getInt("duration_days"));
        p.setHighlights(rs.getString("highlights"));
        p.setTransportIncluded(rs.getString("transport_included"));
        p.setDescription(rs.getString("description"));
        p.setDestinationName(rs.getString("dname"));
        return p;
    }

    private List<PackageModel> filterFallback(Integer destId, String type, Double minBudget, Double maxBudget, String season, String climate) {
        List<PackageModel> all = getFallbackPackages();
        List<PackageModel> out = new ArrayList<PackageModel>();
        for (PackageModel p : all) {
            if (destId != null && destId.intValue() > 0 && p.getDestId() != destId.intValue()) continue;
            if (type != null && !type.trim().isEmpty() && !p.getType().equalsIgnoreCase(type.trim())) continue;
            if (minBudget != null && p.getBasePrice() < minBudget.doubleValue()) continue;
            if (maxBudget != null && p.getBasePrice() > maxBudget.doubleValue()) continue;
            String seasonHint = p.getDescription() == null ? "" : p.getDescription();
            String climateHint = p.getHighlights() == null ? "" : p.getHighlights();
            if (season != null && !season.trim().isEmpty() && seasonHint.toLowerCase().indexOf(season.trim().toLowerCase()) < 0) continue;
            if (climate != null && !climate.trim().isEmpty() && climateHint.toLowerCase().indexOf(climate.trim().toLowerCase()) < 0) continue;
            out.add(p);
        }
        return out;
    }

    private List<PackageModel> getFallbackPackages() {
        List<PackageModel> list = new ArrayList<PackageModel>();
        list.add(make(201, 1, "Goa Sunset Escape", "Goa", "COUPLE", 18999, 4, "Beach, Tropical, Sunset Cruise", "Flight + Cab", "Winter special | Offer 20%"));
        list.add(make(202, 1, "Goa Friends Party Trail", "Goa", "GROUP", 25999, 4, "Nightlife, Tropical, Beach clubs", "Train + Local transfer", "Weekend deal | Offer 15%"));
        list.add(make(203, 2, "Manali Snow Adventure", "Manali", "SOLO", 16999, 5, "Snow trek, Cold, Solang Valley", "Volvo + Shared taxi", "Summer and winter trip | Offer 18%"));
        list.add(make(204, 2, "Manali Group Explorer", "Manali", "GROUP", 31999, 5, "Rohtang, Cold, River rafting", "Volvo + Tempo", "Group saver | Offer 22%"));
        list.add(make(205, 3, "Kerala Backwater Bliss", "Kerala", "COUPLE", 22999, 5, "Houseboat, Humid, Tea gardens", "Flight + Boat transfer", "Monsoon romance | Offer 12%"));
        list.add(make(206, 4, "Dubai Skyline Premium", "Dubai", "COUPLE", 56999, 5, "Desert safari, Hot-Arid, Marina", "Flight + Airport transfer", "Winter festival offer 25%"));
        list.add(make(207, 5, "Bali Island Retreat", "Bali", "SOLO", 48999, 6, "Temple tour, Tropical, Ubud", "Flight + Scooter rental", "Spring break offer 17%"));
        list.add(make(208, 6, "Paris Romance Classic", "Paris", "COUPLE", 67999, 6, "Eiffel view, Mild, Seine cruise", "Flight + Metro pass", "Spring bloom offer 14%"));
        list.add(make(209, 7, "Udaipur Royal Lakes", "Udaipur", "COUPLE", 23999, 4, "City Palace, Dry, Lake Pichola", "Flight + Private cab", "Heritage offer 16%"));
        list.add(make(210, 8, "Singapore Urban Escape", "Singapore", "SOLO", 52999, 5, "Marina Bay, Tropical, Sentosa", "Flight + Metro pass", "City deal offer 13%"));
        list.add(make(211, 9, "Tokyo Sakura Trail", "Tokyo", "GROUP", 73999, 6, "Shibuya, Temperate, Mt Fuji day trip", "Flight + Rail pass", "Spring offer 18%"));
        return list;
    }

    private PackageModel make(int id, int destId, String name, String dName, String type, double price, int days, String highlights, String transport, String desc) {
        PackageModel p = new PackageModel();
        p.setPkgId(id);
        p.setDestId(destId);
        p.setName(name);
        p.setDestinationName(dName);
        p.setType(type);
        p.setBasePrice(price);
        p.setDurationDays(days);
        p.setHighlights(highlights);
        p.setTransportIncluded(transport);
        p.setDescription(desc);
        return p;
    }
}
