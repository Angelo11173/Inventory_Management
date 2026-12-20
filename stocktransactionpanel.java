import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class stocktransactionpanel extends Abstractodulepanel {
    private JComboBox<ProductItem> cmbProduct;
    private JComboBox<String> cmbType;
    private JTextField txtQuantity, txtRemarks, txtSearch;
    private JTable tblTransactions;
    private DefaultTableModel model;

    private static class ProductItem {
        int id; String name; int currentStock;
        ProductItem(int id, String name, int currentStock) { this.id = id; this.name = name; this.currentStock = currentStock; }
        @Override public String toString() { return name + " (Available: " + currentStock + ")"; }
    }

    public stocktransactionpanel() {
        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        setBackground(new Color(248, 249, 250));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(248, 249, 250));
        JLabel lblTitle = new JLabel("Stock-In & Stock-Out Transactions");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 22));
        headerPanel.add(lblTitle, BorderLayout.WEST);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        searchPanel.setBackground(new Color(248, 249, 250));
        searchPanel.add(new JLabel("Filter Product:"));
        txtSearch = new JTextField(18);
        JButton btnSearch = createStyledButton("Filter", PRIMARY_COLOR, Color.WHITE);
        searchPanel.add(txtSearch);
        searchPanel.add(btnSearch);
        headerPanel.add(searchPanel, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createTitledBorder("New Stock Transaction"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 10, 6, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; formPanel.add(new JLabel("Select Product:*"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; cmbProduct = new JComboBox<>(); formPanel.add(cmbProduct, gbc);

        gbc.gridx = 2; gbc.gridy = 0; gbc.weightx = 0; formPanel.add(new JLabel("Movement Type:*"), gbc);
        gbc.gridx = 3; gbc.weightx = 1.0; cmbType = new JComboBox<>(new String[]{"STOCK-IN", "STOCK-OUT"}); formPanel.add(cmbType, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0; formPanel.add(new JLabel("Quantity:*"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; txtQuantity = new JTextField(); formPanel.add(txtQuantity, gbc);

        gbc.gridx = 2; gbc.gridy = 1; gbc.weightx = 0; formPanel.add(new JLabel("Remarks / Reference:"), gbc);
        gbc.gridx = 3; gbc.weightx = 1.0; txtRemarks = new JTextField(); formPanel.add(txtRemarks, gbc);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        btnPanel.setBackground(Color.WHITE);
        JButton btnProcess = createStyledButton("Record Stock", ACCENT_GREEN, Color.WHITE);
        JButton btnClear = createStyledButton("Clear", Color.GRAY, Color.WHITE);
        btnPanel.add(btnProcess); btnPanel.add(btnClear);

        gbc.gridx = 1; gbc.gridy = 2; gbc.gridwidth = 3;
        formPanel.add(btnPanel, gbc);

        model = new DefaultTableModel(new String[]{"Trans ID", "Product Name", "Type", "Quantity", "Date & Time", "Remarks"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblTransactions = new JTable(model);
        tblTransactions.setRowHeight(26);
        tblTransactions.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));

        JPanel centerContainer = new JPanel(new BorderLayout(15, 15));
        centerContainer.setBackground(new Color(248, 249, 250));
        centerContainer.add(formPanel, BorderLayout.NORTH);
        centerContainer.add(new JScrollPane(tblTransactions), BorderLayout.CENTER);
        add(centerContainer, BorderLayout.CENTER);

        loadProductsList();
        loadData("");

        btnSearch.addActionListener(e -> loadData(txtSearch.getText().trim()));
        btnProcess.addActionListener(e -> recordTransaction());
        btnClear.addActionListener(e -> clearForm());
    }

    private void loadProductsList() {
        cmbProduct.removeAllItems();
        try (Connection con = DBConnection.getConnection();
             ResultSet rs = con.prepareStatement("SELECT product_id, product_name, stock_quantity FROM products ORDER BY product_name").executeQuery()) {
            while (rs.next()) {
                cmbProduct.addItem(new ProductItem(rs.getInt("product_id"), rs.getString("product_name"), rs.getInt("stock_quantity")));
            }
        } catch (SQLException ex) {
            showError("Error loading products: " + ex.getMessage());
        }
    }

    @Override
    public void loadData(String keyword) {
        model.setRowCount(0);
        String sql = "SELECT t.transaction_id, p.product_name, t.transaction_type, t.quantity, t.transaction_date, t.remarks " +
                     "FROM stock_transactions t JOIN products p ON t.product_id = p.product_id " +
                     "WHERE p.product_name LIKE ? OR t.transaction_type LIKE ? ORDER BY t.transaction_date DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1, "%" + keyword + "%");
            pst.setString(2, "%" + keyword + "%");
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("transaction_id"),
                    rs.getString("product_name"),
                    rs.getString("transaction_type"),
                    rs.getInt("quantity"),
                    rs.getTimestamp("transaction_date"),
                    rs.getString("remarks")
                });
            }
        } catch (SQLException ex) {
            showError("Failed to load transaction history: " + ex.getMessage());
        }
    }

    private void recordTransaction() {
        ProductItem selectedProd = (ProductItem) cmbProduct.getSelectedItem();
        if (selectedProd == null) {
            showError("Please select a product.");
            return;
        }
        try {
            int qty = Integer.parseInt(txtQuantity.getText().trim());
            if (qty <= 0) {
                showError("Quantity must be greater than 0.");
                return;
            }
            String type = cmbType.getSelectedItem().toString();
            String remarks = txtRemarks.getText().trim();

            if (type.equals("STOCK-OUT") && qty > selectedProd.currentStock) {
                showError("Insufficient stock! Only " + selectedProd.currentStock + " units available.");
                return;
            }

            if (showConfirm("Confirm " + type + " of " + qty + " units for " + selectedProd.name + "?")) {
                try (Connection con = DBConnection.getConnection()) {
                    PreparedStatement insPst = con.prepareStatement("INSERT INTO stock_transactions (product_id, transaction_type, quantity, remarks) VALUES (?, ?, ?, ?)");
                    insPst.setInt(1, selectedProd.id);
                    insPst.setString(2, type);
                    insPst.setInt(3, qty);
                    insPst.setString(4, remarks);
                    insPst.executeUpdate();

                    String updSql = type.equals("STOCK-IN")
                            ? "UPDATE products SET stock_quantity = stock_quantity + ? WHERE product_id = ?"
                            : "UPDATE products SET stock_quantity = stock_quantity - ? WHERE product_id = ?";
                    PreparedStatement updPst = con.prepareStatement(updSql);
                    updPst.setInt(1, qty);
                    updPst.setInt(2, selectedProd.id);
                    updPst.executeUpdate();

                    showSuccess(type + " recorded and product stock updated!");
                    clearForm();
                    loadProductsList();
                    loadData("");
                }
            }
        } catch (NumberFormatException nfe) {
            showError("Please enter a valid whole number for Quantity.");
        } catch (SQLException ex) {
            showError("Database Error: " + ex.getMessage());
        }
    }

    @Override
    public void clearForm() {
        txtQuantity.setText("");
        txtRemarks.setText("");
        txtSearch.setText("");
    }
}