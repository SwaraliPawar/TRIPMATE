package com.tripmate.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import com.tripmate.model.Booking;
import com.tripmate.model.BookingView;
import com.tripmate.util.DBConnection;

public class BookingDAO {

    private int nextId(Connection con) throws Exception {
        try (PreparedStatement ps = con.prepareStatement("SELECT NVL(MAX(booking_id),0)+1 FROM bookings");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    public int create(Booking booking) {
        String sql = "INSERT INTO bookings(booking_id,user_id,pkg_id,trip_type,travel_date,people_count,total_amount,status,group_split_details) VALUES(?,?,?,?,?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            int id = nextId(con);
            ps.setInt(1, id);
            ps.setInt(2, booking.getUserId());
            ps.setInt(3, booking.getPkgId());
            ps.setString(4, booking.getTripType());
            ps.setDate(5, booking.getTravelDate());
            ps.setInt(6, booking.getPeopleCount());
            ps.setDouble(7, booking.getTotalAmount());
            ps.setString(8, booking.getStatus());
            ps.setString(9, booking.getGroupSplitDetails());
            if (ps.executeUpdate() > 0) return id;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return -1;
    }

    public List<BookingView> listByUser(int userId) {
        List<BookingView> list = new ArrayList<BookingView>();
        String sql = "SELECT b.booking_id,p.name AS pname,d.name AS dname,b.trip_type,TO_CHAR(b.travel_date,'YYYY-MM-DD') AS tdate,b.people_count,b.total_amount,b.status,b.group_split_details "
                + "FROM bookings b JOIN packages p ON p.pkg_id=b.pkg_id JOIN destinations d ON d.dest_id=p.dest_id "
                + "WHERE b.user_id=? ORDER BY b.booking_id DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    BookingView v = new BookingView();
                    v.setBookingId(rs.getInt("booking_id"));
                    v.setPackageName(rs.getString("pname"));
                    v.setDestinationName(rs.getString("dname"));
                    v.setTripType(rs.getString("trip_type"));
                    v.setTravelDate(rs.getString("tdate"));
                    v.setPeopleCount(rs.getInt("people_count"));
                    v.setTotalAmount(rs.getDouble("total_amount"));
                    v.setStatus(rs.getString("status"));
                    v.setSplitDetails(rs.getString("group_split_details"));
                    list.add(v);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
}
