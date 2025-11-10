package com.minishoppingbillingsystem.dao;

import com.minishoppingbillingsystem.model.User;
import com.minishoppingbillingsystem.util.DBUtil;

import java.sql.*;

public class Userdao {
    public boolean register(User u) throws SQLException {
        String sql = "INSERT INTO users(username,password,shop_name,address,mobile,gstin,owner_name) VALUES(?,?,?,?,?,?,?)";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, u.getUsername());
            ps.setString(2, u.getPassword());
            ps.setString(3, u.getShopName());
            ps.setString(4, u.getAddress());
            ps.setString(5, u.getMobile());
            ps.setString(6, u.getGstin());
            ps.setString(7, u.getOwnerName());
            return ps.executeUpdate() == 1;
        }
    }

    public User login(String username, String password) throws SQLException {
        String sql = "SELECT * FROM users WHERE username=? AND password=?";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    User u = new User();
                    u.setId(rs.getInt("id"));
                    u.setUsername(rs.getString("username"));
                    u.setShopName(rs.getString("shop_name"));
                    u.setAddress(rs.getString("address"));
                    u.setMobile(rs.getString("mobile"));
                    u.setGstin(rs.getString("gstin"));
                    u.setOwnerName(rs.getString("owner_name"));
                    return u;
                }
            }
        }
        return null;
    }
}
