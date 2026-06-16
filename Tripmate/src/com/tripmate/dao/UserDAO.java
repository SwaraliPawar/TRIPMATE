package com.tripmate.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import com.tripmate.model.User;
import com.tripmate.util.DBConnection;

public class UserDAO {

    private int nextId(Connection con) throws Exception {
        try (PreparedStatement ps = con.prepareStatement("SELECT NVL(MAX(user_id),0)+1 FROM users");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    public boolean register(User user) {
        String sql = "INSERT INTO users(user_id,name,email,password,role,phone) VALUES(?,?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) return false;
            if (emailExists(user.getEmail())) return false;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
            int id = nextId(con);
            ps.setInt(1, id);
            ps.setString(2, user.getName());
            ps.setString(3, user.getEmail());
            ps.setString(4, user.getPassword());
            ps.setString(5, user.getRole() == null ? "USER" : user.getRole());
            ps.setString(6, user.getPhone());
            return ps.executeUpdate() > 0;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public User login(String email, String password) {
        String sql = "SELECT user_id,name,email,role,phone FROM users WHERE email=? AND password=?";
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) return null;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    User u = new User();
                    u.setUserId(rs.getInt("user_id"));
                    u.setName(rs.getString("name"));
                    u.setEmail(rs.getString("email"));
                    u.setRole(rs.getString("role"));
                    u.setPhone(rs.getString("phone"));
                    return u;
                }
            }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public User findById(int userId) {
        String sql = "SELECT user_id,name,email,role,phone FROM users WHERE user_id=?";
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) return null;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    User u = new User();
                    u.setUserId(rs.getInt("user_id"));
                    u.setName(rs.getString("name"));
                    u.setEmail(rs.getString("email"));
                    u.setRole(rs.getString("role"));
                    u.setPhone(rs.getString("phone"));
                    return u;
                }
            }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean emailExists(String email) {
        String sql = "SELECT 1 FROM users WHERE UPPER(email)=UPPER(?)";
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) return false;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, email);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }
}
