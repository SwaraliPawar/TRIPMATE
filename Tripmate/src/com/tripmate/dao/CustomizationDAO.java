package com.tripmate.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import com.tripmate.model.Customization;
import com.tripmate.util.DBConnection;

public class CustomizationDAO {

    private int nextId(Connection con) throws Exception {
        try (PreparedStatement ps = con.prepareStatement("SELECT NVL(MAX(custom_id),0)+1 FROM customizations");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    public boolean create(Customization custom) {
        String sql = "INSERT INTO customizations(custom_id,booking_id,added_places,adjusted_budget,discount_applied) VALUES(?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            int id = nextId(con);
            ps.setInt(1, id);
            ps.setInt(2, custom.getBookingId());
            ps.setString(3, custom.getAddedPlaces());
            ps.setDouble(4, custom.getAdjustedBudget());
            ps.setDouble(5, custom.getDiscountApplied());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
