import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class CategoriesPanel extends Abstractodulepanel {
    private JTextField txtName, txtDescription, txtSearch;
    private JTable tblCategories;
    private DefaultTableModel model;
    private int selectedCategoryId = -1;

    public CategoriesPanel() {
        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        setBackground(new Color(248, 249, 250));

        // Top Header + Search
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(248, 249, 250));
        JLabel lblTitle = new JLabel("Categories Management");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 22));
        headerPanel.add(lblTitle, BorderLayout.WEST);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        searchPanel.setBackground(new Color(248, 249, 250));
        searchPanel.add(new JLabel("Search Category:"));
        txtSearch = new JTextField(18);
        JButton btnSearch = createStyledButton("Search", PRIMARY_COLOR, Color.WHITE);
        searchPanel.add(txtSearch);
        searchPanel.add(btnSearch);
        headerPanel.add(searchPanel, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        // Form Panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createTitledBorder("Category Information"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Category Name:*"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtName = new JTextField(25);
        formPanel.add(txtName, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        formPanel.add(new JLabel("Description:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtDescription = new JTextField(25);
        formPanel.add(txtDescription, gbc);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        btnPanel.setBackground(Color.WHITE);
        JButton btnAdd = createStyledButton("Add New", ACCENT_GREEN, Color.WHITE);
        JButton btnUpdate = createStyledButton("Update", ACCENT_BLUE, Color.WHITE);
        JButton btnDelete = createStyledButton("Delete", ACCENT_RED, Color.WHITE);
        JButton btnClear = createStyledButton("Clear", Color.GRAY, Color.WHITE);
        btnPanel.add(btnAdd); btnPanel.add(btnUpdate); btnPanel.add(btnDelete); btnPanel.add(btnClear);

        gbc.gridx = 1; gbc.gridy = 2;
        formPanel.add(btnPanel, gbc);

        // Table Panel
        model = new DefaultTableModel(new String[]{"Category ID", "Category Name", "Description"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblCategories = new JTable(model);
        tblCategories.setRowHeight(26);
        tblCategories.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));

        JPanel centerContainer = new JPanel(new BorderLayout(15, 15));
        centerContainer.setBackground(new Color(248, 249, 250));
        centerContainer.add(formPanel, BorderLayout.NORTH);
        centerContainer.add(new JScrollPane(tblCategories), BorderLayout.CENTER);
        add(centerContainer, BorderLayout.CENTER);

        // Event Listeners
        tblCategories.getSelectionModel().addListSelectionListener(e -> {
            int row = tblCategories.getSelectedRow();
            if (row >= 0) {
                selectedCategoryId = Integer.parseInt(model.getValueAt(row, 0).toString());
                txtName.setText(model.getValueAt(row, 1).toString());
                Object descObj = model.getValueAt(row, 2);
                txtDescription.setText(descObj != null ? descObj.toString() : "");
            }
        });

        btnSearch.addActionListener(e -> loadData(txtSearch.getText().trim()));
        btnAdd.addActionListener(e -> insertCategory());
        btnUpdate.addActionListener(e -> updateCategory());
        btnDelete.addActionListener(e -> deleteCategory());
        btnClear.addActionListener(e -> clearForm());

        loadData("");
    }

    @Override
    public void loadData(String keyword) {
        model.setRowCount(0);
        String sql = "SELECT * FROM categories WHERE category_name LIKE ? OR description LIKE ? ORDER BY category_id DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1, "%" + keyword + "%");
            pst.setString(2, "%" + keyword + "%");
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("category_id"),
                    rs.getString("category_name"),
                    rs.getString("description")
                });
            }
        } catch (SQLException ex) {
            showError("Failed to load categories: " + ex.getMessage());
        }
    }

    private void insertCategory() {
        String name = txtName.getText().trim();
        String desc = txtDescription.getText().trim();
        if (name.isEmpty()) {
            showError("Category Name is required.");
            return;
        }
        String sql = "INSERT INTO categories (category_name, description) VALUES (?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1, name);
            pst.setString(2, desc);
            pst.executeUpdate();
            showSuccess("Category '" + name + "' added successfully!");
            clearForm();
            loadData("");
        } catch (SQLException ex) {
            showError("Error adding category (may already exist): " + ex.getMessage());
        }
    }

    private void updateCategory() {
        if (selectedCategoryId == -1) {
            showError("Please select a category from the table to update.");
            return;
        }
        String name = txtName.getText().trim();
        String desc = txtDescription.getText().trim();
        if (name.isEmpty()) {
            showError("Category Name cannot be empty.");
            return;
        }
        if (showConfirm("Update selected category record?")) {
            String sql = "UPDATE categories SET category_name = ?, description = ? WHERE category_id = ?";
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement pst = con.prepareStatement(sql)) {
                pst.setString(1, name);
                pst.setString(2, desc);
                pst.setInt(3, selectedCategoryId);
                pst.executeUpdate();
                showSuccess("Category updated successfully!");
                clearForm();
                loadData("");
            } catch (SQLException ex) {
                showError("Error updating category: " + ex.getMessage());
            }
        }
    }

    private void deleteCategory() {
        if (selectedCategoryId == -1) {
            showError("Please select a category from the table to delete.");
            return;
        }
        if (showConfirm("Are you sure you want to delete this category? Products under it will lose their category assignment.")) {
            String sql = "DELETE FROM categories WHERE category_id = ?";
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement pst = con.prepareStatement(sql)) {
                pst.setInt(1, selectedCategoryId);
                pst.executeUpdate();
                showSuccess("Category deleted successfully!");
                clearForm();
                loadData("");
            } catch (SQLException ex) {
                showError("Error deleting category: " + ex.getMessage());
            }
        }
    }

    @Override
    public void clearForm() {
        selectedCategoryId = -1;
        txtName.setText("");
        txtDescription.setText("");
        txtSearch.setText("");
        tblCategories.clearSelection();
    }
}