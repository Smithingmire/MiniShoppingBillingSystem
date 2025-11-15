package com.minishoppingbillingsystem.dao;

import com.minishoppingbillingsystem.model.BillItem;
import com.minishoppingbillingsystem.model.BillSummary;
import com.minishoppingbillingsystem.util.DBUtil;

import java.sql.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class Billdao {

    /**
     * Save a bill and its items in a transaction.
     * Returns generated bill id (>0) on success, -1 on failure.
     */
    public int saveBill(String billNo, int userId, String customerName, int totalItems,
                        double subtotal, double totalGst, double discount, double totalAmount,
                        String greeting, List<BillItem> items) throws SQLException {

        String insertBillSql = "INSERT INTO bills (bill_no, user_id, customer_name, total_items, subtotal, total_gst, discount, total_amount, greeting_message) VALUES (?,?,?,?,?,?,?,?,?)";
        String insertItemSql = "INSERT INTO bill_items (bill_id, product_id, qty, unit_price, gst_amount, line_total) VALUES (?,?,?,?,?,?)";

        try (Connection conn = DBUtil.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement psBill = conn.prepareStatement(insertBillSql, Statement.RETURN_GENERATED_KEYS)) {
                psBill.setString(1, billNo);
                psBill.setInt(2, userId);
                psBill.setString(3, customerName);
                psBill.setInt(4, totalItems);
                psBill.setBigDecimal(5, BigDecimal.valueOf(subtotal));
                psBill.setBigDecimal(6, BigDecimal.valueOf(totalGst));
                psBill.setBigDecimal(7, BigDecimal.valueOf(discount));
                psBill.setBigDecimal(8, BigDecimal.valueOf(totalAmount));
                psBill.setString(9, greeting);

                int ok = psBill.executeUpdate();
                if (ok != 1) {
                    conn.rollback();
                    return -1;
                }

                int billId;
                try (ResultSet gk = psBill.getGeneratedKeys()) {
                    if (gk.next()) billId = gk.getInt(1);
                    else { conn.rollback(); return -1; }
                }

                try (PreparedStatement psItem = conn.prepareStatement(insertItemSql)) {
                    for (BillItem it : items) {
                        psItem.setInt(1, billId);
                        psItem.setInt(2, it.getProductId());
                        psItem.setInt(3, it.getQty());
                        psItem.setBigDecimal(4, it.getUnitPrice());
                        psItem.setBigDecimal(5, it.getGstAmount());
                        psItem.setBigDecimal(6, it.getLineTotal());
                        psItem.addBatch();
                    }
                    psItem.executeBatch();
                }

                conn.commit();
                return billId;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    /**
     * List recent bills for a given user.
     */
    public List<BillSummary> listRecentBills(int userId, int limit) throws SQLException {
        String sql = "SELECT id, bill_no, customer_name, total_amount, created_at FROM bills WHERE user_id=? ORDER BY created_at DESC LIMIT ?";
        List<BillSummary> out = new ArrayList<>();
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    BillSummary s = new BillSummary();
                    s.setId(rs.getInt("id"));
                    s.setBillNo(rs.getString("bill_no"));
                    s.setCustomerName(rs.getString("customer_name"));
                    s.setTotalAmount(rs.getDouble("total_amount"));
                    s.setCreatedAt(rs.getTimestamp("created_at"));
                    out.add(s);
                }
            }
        }
        return out;
    }

    /**
     * Today's total amount for user.
     */
    public BigDecimal getTodayTotalAmount(int userId) throws SQLException {
        String sql = "SELECT IFNULL(SUM(total_amount),0) as tot FROM bills WHERE DATE(created_at)=CURDATE() AND user_id=?";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getBigDecimal("tot");
            }
        }
        return BigDecimal.ZERO;
    }

    /**
     * Build HTML for a saved bill (used for preview/print from history).
     */
    public String buildBillHtmlById(int billId) throws SQLException {
        String billSql = "SELECT b.*, u.shop_name, u.address, u.gstin FROM bills b JOIN users u ON b.user_id = u.id WHERE b.id = ?";
        String itemsSql = "SELECT bi.*, p.name, p.sku FROM bill_items bi JOIN products p ON bi.product_id = p.id WHERE bi.bill_id = ?";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement psBill = c.prepareStatement(billSql);
             PreparedStatement psItems = c.prepareStatement(itemsSql)) {

            psBill.setInt(1, billId);
            try (ResultSet rb = psBill.executeQuery()) {
                if (!rb.next()) return null;

                String shopName = rb.getString("shop_name");
                String address = rb.getString("address");
                String gstin = rb.getString("gstin");
                String billNo = rb.getString("bill_no");
                String customer = rb.getString("customer_name");
                double subtotal = rb.getDouble("subtotal");
                double totalGst = rb.getDouble("total_gst");
                double totalAmount = rb.getDouble("total_amount");
                Timestamp created = rb.getTimestamp("created_at");

                psItems.setInt(1, billId);
                StringBuilder rows = new StringBuilder();
                try (ResultSet ri = psItems.executeQuery()) {
                    while (ri.next()) {
                        String nm = ri.getString("name");
                        String sku = ri.getString("sku");
                        int qty = ri.getInt("qty");
                        double unit = ri.getDouble("unit_price");
                        double gst = ri.getDouble("gst_amount");
                        double line = ri.getDouble("line_total");
                        rows.append("<tr>")
                            .append("<td>").append(escape(nm)).append("</td>")
                            .append("<td>").append(qty).append("</td>")
                            .append("<td>").append(String.format("%.2f", unit)).append("</td>")
                            .append("<td>").append(String.format("%.2f", gst)).append("</td>")
                            .append("<td>").append(String.format("%.2f", line)).append("</td>")
                            .append("</tr>");
                    }
                }

                StringBuilder html = new StringBuilder();
                html.append("<html><body style='font-family:Segoe UI,Arial;'>");
                html.append("<h2>").append(escape(shopName)).append("</h2>");
                html.append("<div>").append(escape(address)).append("</div>");
                html.append("<div>GSTIN: ").append(escape(gstin)).append("</div>");
                html.append("<hr/>");
                html.append("<div>Bill No: <b>").append(escape(billNo)).append("</b></div>");
                html.append("<div>Date: ").append(created.toString()).append("</div>");
                if (customer != null && !customer.isEmpty()) html.append("<div>Customer: ").append(escape(customer)).append("</div>");
                html.append("<table border='1' cellpadding='6' cellspacing='0' style='border-collapse:collapse;width:100%;'>");
                html.append("<thead><tr><th>Item</th><th>Qty</th><th>Rate</th><th>GST</th><th>Total</th></tr></thead><tbody>");
                html.append(rows.toString());
                html.append("</tbody></table>");
                html.append("<div style='text-align:right'><div>Subtotal: ").append(String.format("%.2f", subtotal)).append("</div>");
                html.append("<div>GST: ").append(String.format("%.2f", totalGst)).append("</div>");
                html.append("<h3>Total: ").append(String.format("%.2f", totalAmount)).append("</h3></div>");
                html.append("</body></html>");
                return html.toString();
            }
        }
    }

    private String escape(String s) {
        if (s == null) return "";
        return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;").replace("\"","&quot;");
    }
}
