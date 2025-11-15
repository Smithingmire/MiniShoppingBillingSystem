package com.minishoppingbillingsystem.dao;

import com.minishoppingbillingsystem.model.User;
import com.minishoppingbillingsystem.util.DBUtil;

import java.sql.*;

public class Userdao {

    public User login(String username, String password) throws SQLException {
        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToUser(rs);
                }
            }
        }
        return null;
    }

    public boolean register(User u) throws SQLException {
        String sql = "INSERT INTO users(username,password,shop_name,address,mobile,gstin,owner_name) VALUES(?,?,?,?,?,?,?)";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, u.getUsername());
            ps.setString(2, u.getPassword());
            ps.setString(3, u.getShopName());
            ps.setString(4, u.getAddress());
            ps.setString(5, u.getMobile());
            ps.setString(6, u.getGstin());
            ps.setString(7, u.getOwnerName());
            int affected = ps.executeUpdate();
            if (affected == 1) {
                try (ResultSet gk = ps.getGeneratedKeys()) {
                    if (gk.next()) {
                        u.setId(gk.getInt(1));
                    }
                }
                return true;
            }
        }
        return false;
    }

    private User mapRowToUser(ResultSet rs) throws SQLException {
        User u = new User();
        u.setId(rs.getInt("id"));
        u.setUsername(rs.getString("username"));
        u.setPassword(rs.getString("password"));
        u.setShopName(rs.getString("shop_name"));
        u.setAddress(rs.getString("address"));
        u.setMobile(rs.getString("mobile"));
        u.setGstin(rs.getString("gstin"));
        u.setOwnerName(rs.getString("owner_name"));
        u.setCreatedAt(rs.getTimestamp("created_at"));
        return u;
    }
}
