package com.minishoppingbillingsystem.ui;

import com.minishoppingbillingsystem.dao.Productdao;
import com.minishoppingbillingsystem.model.Product;
import com.minishoppingbillingsystem.model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;

public class ProductManagerFrame extends JFrame {
    private final Productdao productdao = new Productdao();
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final MainDashboard dashboard;
    private final User currentUser; // ✅ store the logged-in user

    public ProductManagerFrame(User user, MainDashboard dashboard) {
        this.currentUser = user;
        this.dashboard = dashboard;
        setTitle("Product Manager - " + user.getShopName());
        setSize(980,640);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        tableModel = new DefaultTableModel(new Object[]{"ID","Barcode","Name","Price","GST%","Stock"},0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(tableModel);
        initUI();
        loadProducts();
    }

    private void initUI() {
        setLayout(new BorderLayout(10,10));
        table.setRowHeight(26);

        // Low stock coloring
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer(){
            @Override public Component getTableCellRendererComponent(JTable tbl, Object val, boolean sel, boolean foc, int row, int col) {
                Component c = super.getTableCellRendererComponent(tbl,val,sel,foc,row,col);
                try {
                    int stock = Integer.parseInt(String.valueOf(tbl.getValueAt(row,5)));
                    c.setForeground(stock <= 0 ? Color.RED : (stock <= 5 ? Color.ORANGE.darker() : Color.BLACK));
                } catch (Exception ex) { c.setForeground(Color.BLACK); }
                return c;
            }
        });

        add(new JScrollPane(table), BorderLayout.CENTER);

        // Bottom form + buttons
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBorder(BorderFactory.createEmptyBorder(8,8,8,8));

        // Form fields
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6,8,6,8);
        c.fill = GridBagConstraints.HORIZONTAL;

        // Row 1: Barcode, Name
        c.gridx = 0; c.gridy = 0;
        form.add(new JLabel("Barcode:"), c);
        c.gridx = 1; c.gridy = 0; c.weightx = 0.35;
        JTextField skuF = new JTextField(); form.add(skuF, c);

        c.gridx = 2; c.gridy = 0; c.weightx = 0;
        form.add(new JLabel("Name:"), c);
        c.gridx = 3; c.gridy = 0; c.weightx = 0.65; c.gridwidth = 3;
        JTextField nameF = new JTextField(); form.add(nameF, c);
        c.gridwidth = 1;

        // Row 2: Price, GST, Stock
        c.gridx = 0; c.gridy = 1;
        form.add(new JLabel("Price:"), c);
        c.gridx = 1; c.gridy = 1;
        JTextField priceF = new JTextField(); form.add(priceF, c);

        c.gridx = 2; c.gridy = 1;
        form.add(new JLabel("GST%:"), c);
        c.gridx = 3; c.gridy = 1;
        JTextField gstF = new JTextField(); form.add(gstF, c);

        c.gridx = 4; c.gridy = 1;
        form.add(new JLabel("Stock:"), c);
        c.gridx = 5; c.gridy = 1;
        JTextField stockF = new JTextField(); stockF.setPreferredSize(new Dimension(90, 28)); form.add(stockF, c);

        bottom.add(form, BorderLayout.CENTER);

        // Buttons
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        JButton addBtn = UIUtils.createButton("Add");
        JButton editBtn = UIUtils.createButton("Edit Selected");
        JButton deleteBtn = UIUtils.createButton("Delete Selected");
        JButton refreshBtn = UIUtils.createButton("Refresh");
        JButton backBtn = UIUtils.createButton("Back");

        Dimension bsize = new Dimension(100, 34);
        for (JButton b : new JButton[]{addBtn, editBtn, deleteBtn, refreshBtn, backBtn}) {
            b.setBackground(Color.GREEN);
            b.setForeground(Color.BLACK);
            b.setPreferredSize(bsize);
            btnRow.add(b);
        }

        bottom.add(btnRow, BorderLayout.EAST);
        add(bottom, BorderLayout.SOUTH);

        // Actions
        addBtn.addActionListener(e -> {
            try {
                String sku = skuF.getText().trim();
                String name = nameF.getText().trim();
                BigDecimal price = new BigDecimal(priceF.getText().trim());
                BigDecimal gst = new BigDecimal(gstF.getText().trim());
                int stock = Integer.parseInt(stockF.getText().trim());
                if (sku.isEmpty() || name.isEmpty()) {
                    JOptionPane.showMessageDialog(this,"Barcode & Name required");
                    return;
                }

                Product p = new Product();
                p.setSku(sku);
                p.setName(name);
                p.setPrice(price);
                p.setGstRate(gst);
                p.setStock(stock);

                boolean ok = productdao.addProduct(p, currentUser.getId()); // ✅ use currentUser here
                if (ok) {
                    JOptionPane.showMessageDialog(this,"Product added");
                    skuF.setText(""); nameF.setText(""); priceF.setText(""); gstF.setText(""); stockF.setText("");
                    loadProducts();
                    if (dashboard != null) dashboard.refreshStatsIfAvailable();
                } else JOptionPane.showMessageDialog(this,"Failed to add product (maybe barcode exists)");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,"Enter valid numeric values for Price/GST/Stock");
            }
        });

        editBtn.addActionListener(e -> {
            int r = table.getSelectedRow();
            if (r < 0) {
                JOptionPane.showMessageDialog(this,"Select product to edit");
                return;
            }
            int id = Integer.parseInt(table.getValueAt(r,0).toString());
            try {
                Product p = productdao.findById(id);
                if (p==null) {
                    JOptionPane.showMessageDialog(this,"Product not found");
                    return;
                }
                showEditDialog(p);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,"Error: "+ex.getMessage());
            }
        });

        deleteBtn.addActionListener(e -> {
            int r = table.getSelectedRow();
            if (r < 0) {
                JOptionPane.showMessageDialog(this,"Select a product to delete");
                return;
            }
            int id = Integer.parseInt(table.getValueAt(r,0).toString());
            int confirm = JOptionPane.showConfirmDialog(this, "Delete selected product?","Confirm",JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) return;
            try {
                boolean ok = productdao.deleteProduct(id);
                if (ok) {
                    JOptionPane.showMessageDialog(this,"Deleted");
                    loadProducts();
                    if (dashboard!=null) dashboard.refreshStatsIfAvailable();
                } else JOptionPane.showMessageDialog(this,"Delete failed");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,"Error: "+ex.getMessage());
            }
        });

        refreshBtn.addActionListener(e -> loadProducts());
        backBtn.addActionListener(e -> {
            this.dispose();
            if (dashboard != null) dashboard.setVisible(true);
        });
    }

    private void showEditDialog(Product p) {
        JDialog dlg = new JDialog(this, "Edit Product - ID " + p.getId(), true);
        dlg.setSize(520,320);
        dlg.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8,8,8,8);
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridx = 0; c.gridy = 0; panel.add(new JLabel("Barcode:"), c);
        c.gridx = 1; c.gridy = 0; JTextField skuF = new JTextField(p.getSku()); skuF.setColumns(30); panel.add(skuF, c);

        c.gridx = 0; c.gridy = 1; panel.add(new JLabel("Name:"), c);
        c.gridx = 1; c.gridy = 1; JTextField nameF = new JTextField(p.getName()); nameF.setColumns(30); panel.add(nameF, c);

        c.gridx = 0; c.gridy = 2; panel.add(new JLabel("Price:"), c);
        c.gridx = 1; c.gridy = 2; JTextField priceF = new JTextField(p.getPrice().toPlainString()); panel.add(priceF, c);

        c.gridx = 0; c.gridy = 3; panel.add(new JLabel("GST%:"), c);
        c.gridx = 1; c.gridy = 3; JTextField gstF = new JTextField(p.getGstRate().toPlainString()); panel.add(gstF, c);

        c.gridx = 0; c.gridy = 4; panel.add(new JLabel("Stock:"), c);
        c.gridx = 1; c.gridy = 4; JTextField stockF = new JTextField(String.valueOf(p.getStock())); panel.add(stockF, c);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT,12,6));
        JButton updateBtn = UIUtils.createButton("Update");
        JButton cancel = UIUtils.createButton("Cancel");
        updateBtn.setBackground(Color.GREEN);
        cancel.setBackground(Color.GREEN);
        updateBtn.setForeground(Color.BLACK);
        cancel.setForeground(Color.BLACK);
        btns.add(updateBtn); btns.add(cancel);

        updateBtn.addActionListener(ev -> {
            try {
                p.setSku(skuF.getText().trim());
                p.setName(nameF.getText().trim());
                p.setPrice(new BigDecimal(priceF.getText().trim()));
                p.setGstRate(new BigDecimal(gstF.getText().trim()));
                p.setStock(Integer.parseInt(stockF.getText().trim()));
                boolean ok = productdao.updateProduct(p);
                if (ok) {
                    JOptionPane.showMessageDialog(dlg,"Updated");
                    dlg.dispose();
                    loadProducts();
                    if (dashboard!=null) dashboard.refreshStatsIfAvailable();
                } else JOptionPane.showMessageDialog(dlg,"Update failed");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dlg,"Invalid values: " + ex.getMessage());
            }
        });

        cancel.addActionListener(ev -> dlg.dispose());
        panel.add(btns, c);
        dlg.add(panel);
        dlg.setVisible(true);
    }

    private void loadProducts() {
        try {
            List<Product> list = productdao.listAll(currentUser.getId()); // ✅ use current user ID
            tableModel.setRowCount(0);
            for (Product p : list) {
                tableModel.addRow(new Object[]{
                        p.getId(), p.getSku(), p.getName(), p.getPrice(), p.getGstRate(), p.getStock()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error loading products: " + ex.getMessage());
        }
    }
}
