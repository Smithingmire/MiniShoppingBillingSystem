package com.minishoppingbillingsystem.dao;

import com.minishoppingbillingsystem.model.Product;
import com.minishoppingbillingsystem.util.DBUtil;

import java.sql.*;
import java.util.*;
import java.math.BigDecimal;

public class Productdao {

    // Get products for specific user
    public List<Product> listAll(int userId) throws SQLException {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT * FROM products WHERE user_id = ? ORDER BY id DESC";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Product p = new Product();
                p.setId(rs.getInt("id"));
                p.setSku(rs.getString("sku"));
                p.setName(rs.getString("name"));
                p.setPrice(rs.getBigDecimal("price"));
                p.setGstRate(rs.getBigDecimal("gst_rate"));
                p.setStock(rs.getInt("stock"));
                list.add(p);
            }
        }
        return list;
    }

    // Add product
    public boolean addProduct(Product p, int userId) throws SQLException {
        String sql = "INSERT INTO products (sku, name, price, gst_rate, stock, user_id) VALUES (?,?,?,?,?,?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, p.getSku());
            ps.setString(2, p.getName());
            ps.setBigDecimal(3, p.getPrice());
            ps.setBigDecimal(4, p.getGstRate());
            ps.setInt(5, p.getStock());
            ps.setInt(6, userId);

            return ps.executeUpdate() > 0;
        }
    }

    // Update product
    public boolean updateProduct(Product p) throws SQLException {
        String sql = "UPDATE products SET sku=?, name=?, price=?, gst_rate=?, stock=? WHERE id=?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, p.getSku());
            ps.setString(2, p.getName());
            ps.setBigDecimal(3, p.getPrice());
            ps.setBigDecimal(4, p.getGstRate());
            ps.setInt(5, p.getStock());
            ps.setInt(6, p.getId());

            return ps.executeUpdate() > 0;
        }
    }

    // Delete product
    public boolean deleteProduct(int id) throws SQLException {
        String sql = "DELETE FROM products WHERE id=?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    // Update stock after billing
    public void updateStock(int productId, int newStock) throws SQLException {
        String sql = "UPDATE products SET stock=? WHERE id=?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, newStock);
            ps.setInt(2, productId);
            ps.executeUpdate();
        }
    }

    // Find product by id
    public Product findById(int id) throws SQLException {
        String sql = "SELECT * FROM products WHERE id=?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                Product p = new Product();
                p.setId(rs.getInt("id"));
                p.setSku(rs.getString("sku"));
                p.setName(rs.getString("name"));
                p.setPrice(rs.getBigDecimal("price"));
                p.setGstRate(rs.getBigDecimal("gst_rate"));
                p.setStock(rs.getInt("stock"));
                return p;
            }
        }
        return null;
    }

    // low stock count
    public int countLowStock(int userId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM products WHERE user_id = ? AND stock <= 5";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        }
        return 0;
    }
}
