package com.minishoppingbillingsystem.dao;

//import com.minishoppingbillingsystem.util;
import com.minishoppingbillingsystem.model.BillItem;
import com.minishoppingbillingsystem.model.BillSummary;
import com.minishoppingbillingsystem.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class Billdao {

    // ✅ Save Bill
    public int saveBill(String billNo, int userId, String customerName, int totalItems,
                        double subtotal, double totalGst, double discount, double totalAmount,
                        String note, List<BillItem> items) {

        String billSql = "INSERT INTO bills (bill_no, user_id, customer_name, total_items, subtotal, total_gst, discount, total_amount, note, created_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, NOW())";
        String itemSql = "INSERT INTO bill_items (bill_id, product_id, qty, unit_price, gst_amount, line_total) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBUtil.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(billSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, billNo);
                ps.setInt(2, userId);
                ps.setString(3, customerName);
                ps.setInt(4, totalItems);
                ps.setDouble(5, subtotal);
                ps.setDouble(6, totalGst);
                ps.setDouble(7, discount);
                ps.setDouble(8, totalAmount);
                ps.setString(9, note);
                ps.executeUpdate();

                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        int billId = rs.getInt(1);

                        try (PreparedStatement itemPs = conn.prepareStatement(itemSql)) {
                            for (BillItem bi : items) {
                                itemPs.setInt(1, billId);
                                itemPs.setInt(2, bi.getProductId());
                                itemPs.setInt(3, bi.getQty());
                                itemPs.setBigDecimal(4, bi.getUnitPrice());
                                itemPs.setBigDecimal(5, bi.getGstAmount());
                                itemPs.setBigDecimal(6, bi.getLineTotal());
                                itemPs.addBatch();
                            }
                            itemPs.executeBatch();
                        }

                        conn.commit();
                        return billId;
                    }
                }
            } catch (Exception e) {
                conn.rollback();
                e.printStackTrace();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    // ✅ Get today's total sales for a user
    public double getTodayTotalAmount(int userId) {
        String sql = "SELECT IFNULL(SUM(total_amount),0) AS total FROM bills WHERE DATE(created_at)=CURDATE() AND user_id=?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getDouble("total");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    // ✅ Get recent bills for this user
    public List<BillSummary> listRecentBills(int userId, int limit) throws SQLException {
        String sql = "SELECT id, bill_no, customer_name, total_amount, created_at FROM bills WHERE user_id=? ORDER BY created_at DESC LIMIT ?";
        List<BillSummary> list = new ArrayList<>();

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, limit);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                BillSummary b = new BillSummary();
                b.setId(rs.getInt("id"));
                b.setBillNo(rs.getString("bill_no"));
                b.setCustomerName(rs.getString("customer_name"));
                b.setTotalAmount(rs.getDouble("total_amount"));
                b.setCreatedAt(rs.getTimestamp("created_at"));
                list.add(b);
            }
        }
        return list;
    }

    // ✅ Rebuild HTML for saved bill
    public String buildBillHtmlById(int id) throws SQLException {
        String sql = """
                SELECT b.bill_no, b.customer_name, b.total_amount, b.subtotal, b.total_gst, b.note, b.created_at,
                       i.qty, i.unit_price, i.gst_amount, i.line_total, p.name AS product_name
                FROM bills b
                JOIN bill_items i ON b.id=i.bill_id
                JOIN products p ON i.product_id=p.id
                WHERE b.id=?
                """;

        StringBuilder html = new StringBuilder();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (!rs.next()) return null;
            String billNo = rs.getString("bill_no");
            String customerName = rs.getString("customer_name");
            double subtotal = rs.getDouble("subtotal");
            double gst = rs.getDouble("total_gst");
            double total = rs.getDouble("total_amount");
            String note = rs.getString("note");
            Timestamp date = rs.getTimestamp("created_at");

            html.append("<html><body style='font-family:Segoe UI;'>")
                .append("<h2 style='text-align:center;'>Bill No: ").append(billNo).append("</h2>")
                .append("<p><b>Customer:</b> ").append(customerName).append("<br>")
                .append("<b>Date:</b> ").append(date).append("</p>")
                .append("<table border='1' width='100%' style='border-collapse:collapse;'>")
                .append("<tr><th>Item</th><th>Qty</th><th>Rate</th><th>GST</th><th>Total</th></tr>")
                .append("<tr><td colspan='5'><i>Items listed below</i></td></tr>");

            rs.beforeFirst();
            while (rs.next()) {
                html.append("<tr>")
                    .append("<td>").append(rs.getString("product_name")).append("</td>")
                    .append("<td align='center'>").append(rs.getInt("qty")).append("</td>")
                    .append("<td align='right'>").append(rs.getDouble("unit_price")).append("</td>")
                    .append("<td align='right'>").append(rs.getDouble("gst_amount")).append("</td>")
                    .append("<td align='right'>").append(rs.getDouble("line_total")).append("</td>")
                    .append("</tr>");
            }

            html.append("</table>")
                .append("<h3 style='text-align:right;'>Subtotal: ").append(subtotal)
                .append(" | GST: ").append(gst)
                .append(" | Total: ").append(total).append("</h3>")
                .append("<p style='text-align:center;'>").append(note).append("</p>")
                .append("</body></html>");
        }
        return html.toString();
    }
}
