package com.minishoppingbillingsystem.ui;

import com.minishoppingbillingsystem.dao.Billdao;
import com.minishoppingbillingsystem.dao.Productdao;
import com.minishoppingbillingsystem.model.BillItem;
import com.minishoppingbillingsystem.model.Product;
import com.minishoppingbillingsystem.model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

public class BillingFrame extends JFrame {
    private final User shopUser;
    private final Productdao productdao = new Productdao();
    private final Billdao billdao = new Billdao();
    private final MainDashboard dashboard;

    private final DefaultTableModel productsModel;
    private final JTable productsTable;
    private final DefaultTableModel cartModel;
    private final JTable cartTable;
    private final JLabel subtotalLbl = new JLabel();
    private final JLabel gstLbl = new JLabel();
    private final JLabel totalLbl = new JLabel();
    private final JTextField searchField = new JTextField();
    private List<Product> loadedProducts = new ArrayList<>();
    private final NumberFormat rupeeFmt = NumberFormat.getCurrencyInstance(new Locale("en","IN"));

    public BillingFrame(User user, MainDashboard dashboard) {
        this.shopUser = user;
        this.dashboard = dashboard;
        setTitle("Billing - " + user.getShopName());
        setSize(1100,640);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        productsModel = new DefaultTableModel(new Object[]{"ID","Product Code","Name","Price","GST%","Stock"},0) {
            @Override public boolean isCellEditable(int r,int c){ return false; }
        };
        productsTable = new JTable(productsModel);

        cartModel = new DefaultTableModel(new Object[]{"ProductId","Name","Qty","UnitPrice","GST Amt","Line Total"},0) {
            @Override public boolean isCellEditable(int r,int c){ return false; }
        };
        cartTable = new JTable(cartModel);

        initUI();
        loadProducts();
    }

    private void initUI() {
        getContentPane().setLayout(new BorderLayout());

        Color greenBorder = new Color(34,139,34);

        // Top panel: title + search
        JPanel top = new JPanel(new BorderLayout(8,8));
        top.setBorder(BorderFactory.createEmptyBorder(8,8,8,8));
        JLabel title = new JLabel("Billing", SwingConstants.LEFT);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(Color.BLACK);
        top.add(title, BorderLayout.WEST);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT,6,0));
        searchPanel.setOpaque(false);
        searchField.setPreferredSize(new Dimension(300,28));
        JButton searchBtn = UIUtils.createButton("Search Product");
        searchBtn.setForeground(Color.BLACK);
        searchPanel.add(searchField);
        searchPanel.add(searchBtn);
        top.add(searchPanel, BorderLayout.EAST);

        add(top, BorderLayout.NORTH);

        // Left: product list
        JPanel left = new JPanel(new BorderLayout(6,6));
        left.setPreferredSize(new Dimension(360,0));
        left.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(greenBorder), "Products"));

        productsTable.setRowHeight(22);
        left.add(new JScrollPane(productsTable), BorderLayout.CENTER);

        JPanel leftBtns = new JPanel(new FlowLayout(FlowLayout.CENTER,8,8));
        JButton manualQtyBtn = UIUtils.createButton("Search+Qty Add");
        manualQtyBtn.setForeground(Color.BLACK);
        JButton addBtn = UIUtils.createButton("Add Selected");
        addBtn.setForeground(Color.BLACK);
        JButton backBtn = UIUtils.createButton("Back");
        backBtn.setForeground(Color.BLACK);
        leftBtns.add(manualQtyBtn);
        leftBtns.add(addBtn);
        leftBtns.add(backBtn);
        left.add(leftBtns, BorderLayout.SOUTH);

        // Center/right: cart and totals
        JPanel right = new JPanel(new BorderLayout(8,8));
        right.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(greenBorder), "Cart"));
        cartTable.setRowHeight(22);
        right.add(new JScrollPane(cartTable), BorderLayout.CENTER);

        JPanel totals = new JPanel(new GridLayout(4,1));
        totals.setBorder(BorderFactory.createEmptyBorder(6,6,6,6));
        totals.add(subtotalLbl);
        totals.add(gstLbl);
        totals.add(totalLbl);

        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.CENTER,10,6));
        JButton removeBtn = UIUtils.createButton("Remove");
        removeBtn.setForeground(Color.BLACK);
        JButton clearBtn = UIUtils.createButton("Clear All");
        clearBtn.setForeground(Color.BLACK);
        JButton previewBtn = UIUtils.createButton("Preview Bill");
        previewBtn.setForeground(Color.BLACK);
        JButton genBtn = UIUtils.createButton("Generate Bill");
        genBtn.setForeground(Color.BLACK);
        actionRow.add(removeBtn); actionRow.add(clearBtn); actionRow.add(previewBtn); actionRow.add(genBtn);
        totals.add(actionRow);

        right.add(totals, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, left, right);
        split.setDividerLocation(380);
        add(split, BorderLayout.CENTER);

        // wire actions
        searchBtn.addActionListener(e -> doSearchAndShowResults(searchField.getText().trim()));
        manualQtyBtn.addActionListener(e -> doSearchAndQtyFlow());
        addBtn.addActionListener(e -> addSelectedFromTable());
        backBtn.addActionListener(e -> { dispose(); if (dashboard!=null) dashboard.setVisible(true); });
        removeBtn.addActionListener(e -> { int r = cartTable.getSelectedRow(); if (r>=0) { cartModel.removeRow(r); recalcTotals(); } });
        clearBtn.addActionListener(e -> { cartModel.setRowCount(0); recalcTotals(); });
        previewBtn.addActionListener(e -> prepareAndShowPreview(false, false)); 
        genBtn.addActionListener(e -> prepareAndShowPreview(true, false)); 
    }

    private void loadProducts() {
        try {
            // ✅ FIX: pass user ID so each shopkeeper sees only their own products
            loadedProducts = productdao.listAll(shopUser.getId());
            refreshProductsModel(loadedProducts);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error loading products: " + ex.getMessage());
        }
    }

    private void refreshProductsModel(List<Product> list) {
        productsModel.setRowCount(0);
        for (Product p : list) {
            productsModel.addRow(new Object[]{p.getId(), p.getSku(), p.getName(), p.getPrice(), p.getGstRate(), p.getStock()});
        }
    }

    private void doSearchAndShowResults(String q) {
        if (q == null || q.isBlank()) { 
            JOptionPane.showMessageDialog(this, "Enter search term (name or Product Code)"); 
            return; 
        }
        String lower = q.toLowerCase();
        List<Product> matches = loadedProducts.stream()
                .filter(p -> (p.getName()!=null && p.getName().toLowerCase().contains(lower)) ||
                        (p.getSku()!=null && p.getSku().toLowerCase().contains(lower)))
                .collect(Collectors.toList());
        if (matches.isEmpty()) { JOptionPane.showMessageDialog(this, "No matching product found"); return; }
        if (matches.size() == 1) {
            Product p = matches.get(0);
            promptQtyAndAdd(p);
            return;
        }
        String[] options = matches.stream().map(p -> p.getId()+" - "+p.getName()+" (Code:"+p.getSku()+", Stock:"+p.getStock()+")").toArray(String[]::new);
        String sel = (String) JOptionPane.showInputDialog(this, "Multiple matches found - pick one", "Select product", JOptionPane.PLAIN_MESSAGE, null, options, options[0]);
        if (sel != null) {
            int id = Integer.parseInt(sel.split(" - ")[0]);
            matches.stream().filter(p -> p.getId()==id).findFirst().ifPresent(this::promptQtyAndAdd);
        }
    }

    private void doSearchAndQtyFlow() {
        String q = JOptionPane.showInputDialog(this, "Enter product name or Product Code to search:");
        if (q == null || q.isBlank()) return;
        doSearchAndShowResults(q.trim());
    }

    private void addSelectedFromTable() {
        int r = productsTable.getSelectedRow();
        if (r < 0) { JOptionPane.showMessageDialog(this, "Select a product first"); return; }
        int id = Integer.parseInt(productsModel.getValueAt(r,0).toString());
        Product p = loadedProducts.stream().filter(x->x.getId()==id).findFirst().orElse(null);
        if (p==null) { JOptionPane.showMessageDialog(this, "Product not found"); return; }
        promptQtyAndAdd(p);
    }

    private void promptQtyAndAdd(Product p) {
        String qtyStr = JOptionPane.showInputDialog(this, "Enter quantity for:\n" + p.getName() + " (Stock: "+p.getStock()+")", "1");
        if (qtyStr == null) return;
        int qty;
        try {
            qty = Integer.parseInt(qtyStr.trim());
            if (qty <= 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter a valid positive integer quantity");
            return;
        }
        if (qty > p.getStock()) {
            JOptionPane.showMessageDialog(this, "Not enough stock");
            return;
        }
        BigDecimal amt = p.getPrice().multiply(BigDecimal.valueOf(qty));
        BigDecimal gst = amt.multiply(p.getGstRate()).divide(BigDecimal.valueOf(100));
        BigDecimal line = amt.add(gst);
        cartModel.addRow(new Object[]{p.getId(), p.getName(), qty, p.getPrice(), gst, line});
        recalcTotals();
    }

    private void recalcTotals() {
        BigDecimal subtotal = BigDecimal.ZERO, totalGst = BigDecimal.ZERO, total = BigDecimal.ZERO;
        for (int i=0;i<cartModel.getRowCount();i++) {
            BigDecimal unit = new BigDecimal(cartModel.getValueAt(i,3).toString());
            int qty = Integer.parseInt(cartModel.getValueAt(i,2).toString());
            BigDecimal gstAmt = new BigDecimal(cartModel.getValueAt(i,4).toString());
            BigDecimal line = new BigDecimal(cartModel.getValueAt(i,5).toString());
            subtotal = subtotal.add(unit.multiply(BigDecimal.valueOf(qty)));
            totalGst = totalGst.add(gstAmt);
            total = total.add(line);
        }
        subtotalLbl.setText("Subtotal: " + rupeeFmt.format(subtotal));
        gstLbl.setText("Total GST: " + rupeeFmt.format(totalGst));
        totalLbl.setText("<html><b>Total: " + rupeeFmt.format(total) + "</b></html>");
    }

    // --- saveBillAndCommit and showPreviewWindow remain same as your version ---
    // (no change needed there, it’s already correct)
    
    private String escapeHtml(String s) {
        if (s==null) return "";
        return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;").replace("\"","&quot;");
    }
    
        /**
     * Prepares bill data and handles saving/printing logic.
     * @param askToSave whether to ask user to save/print (true when clicking Generate Bill)
     * @param forcePreviewOnly if true, only preview (used by certain flows)
     */
    private void prepareAndShowPreview(boolean askToSave, boolean forcePreviewOnly) {
        if (cartModel.getRowCount()==0) { 
            JOptionPane.showMessageDialog(this,"Cart empty"); 
            return; 
        }
        try {
            List<BillItem> items = new ArrayList<>();
            BigDecimal subtotal = BigDecimal.ZERO, totalGst = BigDecimal.ZERO, totalAmount = BigDecimal.ZERO;

            StringBuilder rowsHtml = new StringBuilder();
            rowsHtml.append("<table style='width:100%;border-collapse:collapse;'>")
                    .append("<thead><tr style='background:#f2f2f2;color:#000;'>")
                    .append("<th style='padding:8px;border:1px solid #ddd;text-align:left'>Item</th>")
                    .append("<th style='padding:8px;border:1px solid #ddd;text-align:center'>Qty</th>")
                    .append("<th style='padding:8px;border:1px solid #ddd;text-align:right'>Rate</th>")
                    .append("<th style='padding:8px;border:1px solid #ddd;text-align:right'>GST</th>")
                    .append("<th style='padding:8px;border:1px solid #ddd;text-align:right'>Total</th></tr></thead><tbody>");

            for (int i=0;i<cartModel.getRowCount();i++) {
                int productId = Integer.parseInt(cartModel.getValueAt(i,0).toString());
                String name = cartModel.getValueAt(i,1).toString();
                int qty = Integer.parseInt(cartModel.getValueAt(i,2).toString());
                BigDecimal unit = new BigDecimal(cartModel.getValueAt(i,3).toString());
                BigDecimal gstAmt = new BigDecimal(cartModel.getValueAt(i,4).toString());
                BigDecimal line = new BigDecimal(cartModel.getValueAt(i,5).toString());

                BillItem bi = new BillItem();
                bi.setProductId(productId);
                bi.setQty(qty);
                bi.setUnitPrice(unit);
                bi.setGstAmount(gstAmt);
                bi.setLineTotal(line);
                items.add(bi);

                subtotal = subtotal.add(unit.multiply(BigDecimal.valueOf(qty)));
                totalGst = totalGst.add(gstAmt);
                totalAmount = totalAmount.add(line);

                rowsHtml.append("<tr>")
                        .append("<td style='padding:6px;border:1px solid #ddd'>").append(escapeHtml(name)).append("</td>")
                        .append("<td style='padding:6px;border:1px solid #ddd;text-align:center'>").append(qty).append("</td>")
                        .append("<td style='padding:6px;border:1px solid #ddd;text-align:right'>").append(rupeeFmt.format(unit)).append("</td>")
                        .append("<td style='padding:6px;border:1px solid #ddd;text-align:right'>").append(rupeeFmt.format(gstAmt)).append("</td>")
                        .append("<td style='padding:6px;border:1px solid #ddd;text-align:right'>").append(rupeeFmt.format(line)).append("</td>")
                        .append("</tr>");
            }
            rowsHtml.append("</tbody></table>");

            String billNo = "BILL-" + new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
            String customerName = JOptionPane.showInputDialog(this, "Customer name:");
            if (customerName == null) customerName = "";
            String greeting = "Thank you for shopping with " + shopUser.getShopName() + "! Visit Again!";

            // Build HTML receipt
            StringBuilder html = new StringBuilder();
            html.append("<html><body style='font-family:Segoe UI, Arial; color:#222;'>")
                .append("<div style='max-width:540px;margin:6px auto;padding:12px;border:1px solid #ddd;'>")
                .append("<div style='text-align:center;'>")
                .append("<h2 style='margin:2px;'>").append(escapeHtml(shopUser.getShopName())).append("</h2>")
                .append("<div style='font-size:12px;color:#555;'>Shopkeeper: ").append(escapeHtml(shopUser.getUsername())).append("</div>")
                .append("</div><hr/>");

            html.append("<div style='display:flex;justify-content:space-between;font-size:12px;margin-bottom:8px;'>")
                .append("<div>Bill No: <b>").append(billNo).append("</b></div>")
                .append("<div>Date: ").append(new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new Date())).append("</div>")
                .append("</div>");

            if (!customerName.isBlank())
                html.append("<div style='margin-bottom:8px;'>Customer Name: <b>").append(escapeHtml(customerName)).append("</b></div>");

            html.append(rowsHtml.toString())
                .append("<div style='margin-top:8px;text-align:right;'>")
                .append("<div>Subtotal: ").append(rupeeFmt.format(subtotal)).append("</div>")
                .append("<div>GST: ").append(rupeeFmt.format(totalGst)).append("</div>")
                .append("<h3 style='margin:6px 0;'>Total: ").append(rupeeFmt.format(totalAmount)).append("</h3>")
                .append("</div>")
                .append("<div style='margin-top:12px;text-align:center;color:#006400;'>").append(escapeHtml(greeting)).append("</div>")
                .append("</div></body></html>");

            // Save/Print logic
            if (askToSave && !forcePreviewOnly) {
                String[] choices = {"Save & Print", "Save Only", "Don't Save (Preview only)", "Cancel"};
                int opt = JOptionPane.showOptionDialog(this,
                        "Do you want to save this bill before printing?\n(If not saved, stock won't be reduced and sale won't be recorded.)",
                        "Save Bill?",
                        JOptionPane.DEFAULT_OPTION,
                        JOptionPane.QUESTION_MESSAGE,
                        null, choices, choices[0]);

                if (opt == 0) {
                    int savedId = saveBillAndCommit(billNo, customerName, subtotal, totalGst, totalAmount, items);
                    if (savedId > 0) showPreviewWindow(html.toString(), true);
                    else JOptionPane.showMessageDialog(this, "Failed to save bill.");
                } else if (opt == 1) {
                    int savedId = saveBillAndCommit(billNo, customerName, subtotal, totalGst, totalAmount, items);
                    if (savedId > 0) JOptionPane.showMessageDialog(this, "Bill saved (No: " + billNo + ").");
                } else if (opt == 2) {
                    showPreviewWindow(html.toString(), false);
                }
            } else {
                showPreviewWindow(html.toString(), false);
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private int saveBillAndCommit(String billNo, String customerName, BigDecimal subtotal, BigDecimal totalGst, BigDecimal totalAmount, List<BillItem> items) {
        try {
            int totalItems = items.stream().mapToInt(BillItem::getQty).sum();
            int billId = billdao.saveBill(
                    billNo, shopUser.getId(), customerName, totalItems,
                    subtotal.doubleValue(), totalGst.doubleValue(), 0.0,
                    totalAmount.doubleValue(), "Thank you for shopping!", items);
            if (billId <= 0) return -1;
            for (BillItem it : items) {
                Product p = loadedProducts.stream().filter(x->x.getId()==it.getProductId()).findFirst().orElse(null);
                if (p != null) productdao.updateStock(p.getId(), p.getStock() - it.getQty());
            }
            loadProducts();
            cartModel.setRowCount(0);
            recalcTotals();
            if (dashboard != null) dashboard.refreshStatsIfAvailable();
            return billId;
        } catch (Exception ex) {
            ex.printStackTrace();
            return -1;
        }
    }

    private void showPreviewWindow(String html, boolean saved) {
        JEditorPane editor = new JEditorPane("text/html", html);
        editor.setEditable(false);
        JScrollPane sc = new JScrollPane(editor);
        sc.setPreferredSize(new Dimension(520,640));

        JFrame preview = new JFrame("Bill Preview");
        preview.setSize(560,720);
        preview.setLocationRelativeTo(this);
        preview.add(sc, BorderLayout.CENTER);

        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        if (saved) {
            JButton print = UIUtils.createButton("Print");
            print.setForeground(Color.BLACK);
            JButton dont = UIUtils.createButton("Don't Print");
            dont.setForeground(Color.BLACK);
            print.addActionListener(evt -> {
                try {
                    boolean done = editor.print();
                    JOptionPane.showMessageDialog(preview, done ? "Printed successfully" : "Print canceled");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(preview,"Print error: " + ex.getMessage());
                }
            });
            dont.addActionListener(evt -> preview.dispose());
            p.add(print); p.add(dont);
        } else {
            JLabel note = new JLabel("<html><em>Bill not saved — printing disabled.</em></html>");
            note.setForeground(Color.RED);
            p.add(note);
            JButton close = UIUtils.createButton("Close Preview");
            close.setForeground(Color.BLACK);
            close.addActionListener(evt -> preview.dispose());
            p.add(close);
        }

        preview.add(p, BorderLayout.SOUTH);
        preview.setVisible(true);
    }

}
