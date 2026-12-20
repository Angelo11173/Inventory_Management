import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class Productpanel extends Abstractodulepanel {
    private JTextField txtName, txtPrice, txtStock, txtSearch;
    private JComboBox<Category> cmbCategory;
    private JComboBox<Supplier> cmbSupplier;
    private JTable tblProducts;
    private DefaultTableModel model;
    private int selectedProductId = -1;

    public Productpanel() {
        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        setBackground(new Color(248, 249, 250));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(248, 249, 250));
        JLabel lblTitle = new JLabel("Products Inventory Management");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 22));
        headerPanel.add(lblTitle, BorderLayout.WEST);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        searchPanel.setBackground(new Color(248, 249, 250));
        searchPanel.add(new JLabel("Search Product:"));
        txtSearch = new JTextField(18);
        JButton btnSearch = createStyledButton("Search", PRIMARY_COLOR, Color.WHITE);
        searchPanel.add(txtSearch);
        searchPanel.add(btnSearch);
        headerPanel.add(searchPanel, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createTitledBorder("Product Details"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 10, 6, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; formPanel.add(new JLabel("Product Name:*"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; txtName = new JTextField(); formPanel.add(txtName, gbc);

        gbc.gridx = 2; gbc.gridy = 0; gbc.weightx = 0; formPanel.add(new JLabel("Category:*"), gbc);
        gbc.gridx = 3; gbc.weightx = 1.0; cmbCategory = new JComboBox<>(); formPanel.add(cmbCategory, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0; formPanel.add(new JLabel("Supplier:*"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; cmbSupplier = new JComboBox<>(); formPanel.add(cmbSupplier, gbc);

        gbc.gridx = 2; gbc.gridy = 1; gbc.weightx = 0; formPanel.add(new JLabel("Unit Price (₱):*"), gbc);
        gbc.gridx = 3; gbc.weightx = 1.0; txtPrice = new JTextField(); formPanel.add(txtPrice, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0; formPanel.add(new JLabel("Stock Quantity:*"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; txtStock = new JTextField(); formPanel.add(txtStock, gbc);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        btnPanel.setBackground(Color.WHITE);
        JButton btnAdd = createStyledButton("Add New", ACCENT_GREEN, Color.WHITE);
        JButton btnUpdate = createStyledButton("Update", ACCENT_BLUE, Color.WHITE);
        JButton btnDelete = createStyledButton("Delete", ACCENT_RED, Color.WHITE);
        JButton btnClear = createStyledButton("Clear", Color.GRAY, Color.WHITE);
        btnPanel.add(btnAdd); btnPanel.add(btnUpdate); btnPanel.add(btnDelete); btnPanel.add(btnClear);

        gbc.gridx = 2; gbc.gridy = 2; gbc.gridwidth = 2;
        formPanel.add(btnPanel, gbc);

        model = new DefaultTableModel(new String[]{"ID", "Product Name", "Category", "Supplier", "Unit Price", "Stock Qty"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblProducts = new JTable(model);
        tblProducts.setRowHeight(26);
        tblProducts.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));

        JPanel centerContainer = new JPanel(new BorderLayout(15, 15));
        centerContainer.setBackground(new Color(248, 249, 250));
        centerContainer.add(formPanel, BorderLayout.NORTH);
        centerContainer.add(new JScrollPane(tblProducts), BorderLayout.CENTER);
        add(centerContainer, BorderLayout.CENTER);

        loadDropdownData();
        loadData("");

        tblProducts.getSelectionModel().addListSelectionListener(e -> {
            int row = tblProducts.getSelectedRow();
            if (row >= 0) {
                selectedProductId = Integer.parseInt(model.getValueAt(row, 0).toString());
                txtName.setText(model.getValueAt(row, 1).toString());
                txtPrice.setText(model.getValueAt(row, 4).toString());
                txtStock.setText(model.getValueAt(row, 5).toString());
            }
        });

        btnSearch.addActionListener(e -> loadData(txtSearch.getText().trim()));
        btnAdd.addActionListener(e -> insertProduct());
        btnUpdate.addActionListener(e -> updateProduct());
        btnDelete.addActionListener(e -> deleteProduct());
        btnClear.addActionListener(e -> clearForm());
    }

    private void loadDropdownData() {
        cmbCategory.removeAllItems();
        cmbSupplier.removeAllItems();
        try (Connection con = DBConnection.getConnection()) {
            ResultSet rsCat = con.prepareStatement("SELECT * FROM categories ORDER BY category_name").executeQuery();
            while (rsCat.next()) {
                cmbCategory.addItem(new Category(rsCat.getInt("category_id"), rsCat.getString("category_name"), rsCat.getString("description")));
            }
            ResultSet rsSup = con.prepareStatement("SELECT * FROM suppliers ORDER BY supplier_name").executeQuery();
            while (rsSup.next()) {
                cmbSupplier.addItem(new Supplier(rsSup.getInt("supplier_id"), rsSup.getString("supplier_name"), rsSup.getString("contact_person"), rsSup.getString("phone"), rsSup.getString("address")));
            }
        } catch (SQLException ex) {
            showError("Error loading dropdown options: " + ex.getMessage());
        }
    }

    @Override
    public void loadData(String keyword) {
        model.setRowCount(0);
        String sql = "SELECT p.product_id, p.product_name, c.category_name, s.supplier_name, p.price, p.stock_quantity " +
                     "FROM products p LEFT JOIN categories c ON p.category_id = c.category_id " +
                     "LEFT JOIN suppliers s ON p.supplier_id = s.supplier_id " +
                     "WHERE p.product_name LIKE ? OR c.category_name LIKE ? ORDER BY p.product_id DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1, "%" + keyword + "%");
            pst.setString(2, "%" + keyword + "%");
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("product_id"),
                    rs.getString("product_name"),
                    rs.getString("category_name"),
                    rs.getString("supplier_name"),
                    String.format("%.2f", rs.getDouble("price")),
                    rs.getInt("stock_quantity")
                });
            }
        } catch (SQLException ex) {
            showError("Failed to load products: " + ex.getMessage());
        }
    }

    private void insertProduct() {
        try {
            String name = txtName.getText().trim();
            Category cat = (Category) cmbCategory.getSelectedItem();
            Supplier sup = (Supplier) cmbSupplier.getSelectedItem();
            if (name.isEmpty() || cat == null || sup == null) {
                showError("Please fill out Product Name, Category, and Supplier.");
                return;
            }
            double price = Double.parseDouble(txtPrice.getText().trim());
            int stock = Integer.parseInt(txtStock.getText().trim());
            if (price < 0 || stock < 0) {
                showError("Price and Stock cannot be negative.");
                return;
            }

            String sql = "INSERT INTO products (product_name, category_id, supplier_id, price, stock_quantity) VALUES (?, ?, ?, ?, ?)";
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement pst = con.prepareStatement(sql)) {
                pst.setString(1, name);
                pst.setInt(2, cat.getCategoryId());
                pst.setInt(3, sup.getSupplierId());
                pst.setDouble(4, price);
                pst.setInt(5, stock);
                pst.executeUpdate();
                showSuccess("Product '" + name + "' added successfully!");
                clearForm();
                loadData("");
            }
        } catch (NumberFormatException nfe) {
            showError("Please enter valid numbers for Price and Stock Quantity.");
        } catch (SQLException ex) {
            showError("Database Error: " + ex.getMessage());
        }
    }

   private void updateProduct() {
        if (selectedProductId == -1) {
            showError("Please select a product from the table to update.");
            return;
        }
        try {
            String name = txtName.getText().trim();
            Category cat = (Category) cmbCategory.getSelectedItem();
            Supplier sup = (Supplier) cmbSupplier.getSelectedItem();
            double price = Double.parseDouble(txtPrice.getText().trim());
            int stock = Integer.parseInt(txtStock.getText().trim());

            if (showConfirm("Save changes to this product?")) {
                String sql = "UPDATE products SET product_name=?, category_id=?, supplier_id=?, price=?, stock_quantity=? WHERE product_id=?";
                try (Connection con = DBConnection.getConnection();
                     PreparedStatement pst = con.prepareStatement(sql)) {
                    pst.setString(1, name);
                    pst.setInt(2, cat.getCategoryId());
                    pst.setInt(3, sup.getSupplierId());
                    pst.setDouble(4, price);
                    pst.setInt(5, stock);
                    pst.setInt(6, selectedProductId);
                    pst.executeUpdate();
                    showSuccess("Product updated successfully!");
                    loadData("");
                    clearForm();
                }
            }
        } catch (NumberFormatException ex) {
            showError("Please enter valid numbers for Price and Stock.");
        } catch (SQLException ex) {
            showError("Database Error: " + ex.getMessage());
        }
    }

    private void deleteProduct() {
        if (selectedProductId == -1) {
            showError("Please select a product from the table to delete.");
            return;
        }
        if (showConfirm("Are you sure you want to delete this product?")) {
            String sql = "DELETE FROM products WHERE product_id=?";
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement pst = con.prepareStatement(sql)) {
                pst.setInt(1, selectedProductId);
                pst.executeUpdate();
                showSuccess("Product deleted successfully!");
                loadData("");
                clearForm();
            } catch (SQLException ex) {
                showError("Database Error: " + ex.getMessage());
            }
        }
    }

    @Override
    public void clearForm() {
        selectedProductId = -1;
        txtName.setText("");
        if (cmbCategory.getItemCount() > 0) cmbCategory.setSelectedIndex(0);
        if (cmbSupplier.getItemCount() > 0) cmbSupplier.setSelectedIndex(0);
        txtPrice.setText("");
        txtStock.setText("");
        tblProducts.clearSelection();
    }
}