import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class SuppliersPanel extends Abstractodulepanel {
    private JTextField txtName, txtContact, txtPhone, txtAddress, txtSearch;
    private JTable tblSuppliers;
    private DefaultTableModel model;
    private int selectedSupplierId = -1;

    public SuppliersPanel() {
        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        setBackground(new Color(248, 249, 250));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(248, 249, 250));
        JLabel lblTitle = new JLabel("Suppliers Management");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 22));
        headerPanel.add(lblTitle, BorderLayout.WEST);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        searchPanel.setBackground(new Color(248, 249, 250));
        searchPanel.add(new JLabel("Search Supplier:"));
        txtSearch = new JTextField(18);
        JButton btnSearch = createStyledButton("Search", PRIMARY_COLOR, Color.WHITE);
        searchPanel.add(txtSearch);
        searchPanel.add(btnSearch);
        headerPanel.add(searchPanel, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createTitledBorder("Supplier Information"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 10, 6, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; formPanel.add(new JLabel("Supplier Name:*"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; txtName = new JTextField(); formPanel.add(txtName, gbc);

        gbc.gridx = 2; gbc.gridy = 0; gbc.weightx = 0; formPanel.add(new JLabel("Contact Person:*"), gbc);
        gbc.gridx = 3; gbc.weightx = 1.0; txtContact = new JTextField(); formPanel.add(txtContact, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0; formPanel.add(new JLabel("Phone Number:*"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; txtPhone = new JTextField(); formPanel.add(txtPhone, gbc);

        gbc.gridx = 2; gbc.gridy = 1; gbc.weightx = 0; formPanel.add(new JLabel("Business Address:"), gbc);
        gbc.gridx = 3; gbc.weightx = 1.0; txtAddress = new JTextField(); formPanel.add(txtAddress, gbc);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        btnPanel.setBackground(Color.WHITE);
        JButton btnAdd = createStyledButton("Add New", ACCENT_GREEN, Color.WHITE);
        JButton btnUpdate = createStyledButton("Update", ACCENT_BLUE, Color.WHITE);
        JButton btnDelete = createStyledButton("Delete", ACCENT_RED, Color.WHITE);
        JButton btnClear = createStyledButton("Clear", Color.GRAY, Color.WHITE);
        btnPanel.add(btnAdd); btnPanel.add(btnUpdate); btnPanel.add(btnDelete); btnPanel.add(btnClear);

        gbc.gridx = 1; gbc.gridy = 2; gbc.gridwidth = 3;
        formPanel.add(btnPanel, gbc);

        model = new DefaultTableModel(new String[]{"ID", "Supplier Name", "Contact Person", "Phone", "Address"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblSuppliers = new JTable(model);
        tblSuppliers.setRowHeight(26);
        tblSuppliers.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));

        JPanel centerContainer = new JPanel(new BorderLayout(15, 15));
        centerContainer.setBackground(new Color(248, 249, 250));
        centerContainer.add(formPanel, BorderLayout.NORTH);
        centerContainer.add(new JScrollPane(tblSuppliers), BorderLayout.CENTER);
        add(centerContainer, BorderLayout.CENTER);

        tblSuppliers.getSelectionModel().addListSelectionListener(e -> {
            int row = tblSuppliers.getSelectedRow();
            if (row >= 0) {
                selectedSupplierId = Integer.parseInt(model.getValueAt(row, 0).toString());
                txtName.setText(model.getValueAt(row, 1).toString());
                txtContact.setText(model.getValueAt(row, 2).toString());
                txtPhone.setText(model.getValueAt(row, 3).toString());
                txtAddress.setText(model.getValueAt(row, 4).toString());
            }
        });

        btnSearch.addActionListener(e -> loadData(txtSearch.getText().trim()));
        btnAdd.addActionListener(e -> insertSupplier());
        btnUpdate.addActionListener(e -> updateSupplier());
        btnDelete.addActionListener(e -> deleteSupplier());
        btnClear.addActionListener(e -> clearForm());

        loadData("");
    }

    @Override
    public void loadData(String keyword) {
        model.setRowCount(0);
        String sql = "SELECT * FROM suppliers WHERE supplier_name LIKE ? OR contact_person LIKE ? ORDER BY supplier_id DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1, "%" + keyword + "%");
            pst.setString(2, "%" + keyword + "%");
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("supplier_id"),
                    rs.getString("supplier_name"),
                    rs.getString("contact_person"),
                    rs.getString("phone"),
                    rs.getString("address")
                });
            }
        } catch (SQLException ex) {
            showError("Failed to load suppliers: " + ex.getMessage());
        }
    }

    private void insertSupplier() {
        if (txtName.getText().trim().isEmpty() || txtContact.getText().trim().isEmpty() || txtPhone.getText().trim().isEmpty()) {
            showError("Supplier Name, Contact Person, and Phone are required.");
            return;
        }
        String sql = "INSERT INTO suppliers (supplier_name, contact_person, phone, address) VALUES (?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1, txtName.getText().trim());
            pst.setString(2, txtContact.getText().trim());
            pst.setString(3, txtPhone.getText().trim());
            pst.setString(4, txtAddress.getText().trim());
            pst.executeUpdate();
            showSuccess("Supplier added successfully!");
            clearForm();
            loadData("");
        } catch (SQLException ex) {
            showError("Database Error: " + ex.getMessage());
        }
    }

    private void updateSupplier() {
        if (selectedSupplierId == -1) {
            showError("Select a supplier from the table first.");
            return;
        }
        if (txtName.getText().trim().isEmpty()) {
            showError("Supplier Name cannot be empty.");
            return;
        }
        if (showConfirm("Update selected supplier information?")) {
            String sql = "UPDATE suppliers SET supplier_name=?, contact_person=?, phone=?, address=? WHERE supplier_id=?";
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement pst = con.prepareStatement(sql)) {
                pst.setString(1, txtName.getText().trim());
                pst.setString(2, txtContact.getText().trim());
                pst.setString(3, txtPhone.getText().trim());
                pst.setString(4, txtAddress.getText().trim());
                pst.setInt(5, selectedSupplierId);
                pst.executeUpdate();
                showSuccess("Supplier updated successfully!");
                clearForm();
                loadData("");
            } catch (SQLException ex) {
                showError("Database Error: " + ex.getMessage());
            }
        }
    }

    private void deleteSupplier() {
        if (selectedSupplierId == -1) {
            showError("Select a supplier from the table to delete.");
            return;
        }
        if (showConfirm("Are you sure you want to delete this supplier?")) {
            String sql = "DELETE FROM suppliers WHERE supplier_id=?";
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement pst = con.prepareStatement(sql)) {
                pst.setInt(1, selectedSupplierId);
                pst.executeUpdate();
                showSuccess("Supplier deleted successfully!");
                clearForm();
                loadData("");
            } catch (SQLException ex) {
                showError("Database Error: " + ex.getMessage());
            }
        }
    }

    @Override
    public void clearForm() {
        selectedSupplierId = -1;
        txtName.setText("");
        txtContact.setText("");
        txtPhone.setText("");
        txtAddress.setText("");
        txtSearch.setText("");
        tblSuppliers.clearSelection();
    }
}
N
James
pst.executeUpdate();
            showSuccess("Supplier added successfully!");
            clearForm();
            loadData("");
        } catch (SQLException ex) {
            showError("Database Error: " + ex.getMessage());
        }
    }

    private void updateSupplier() {
        if (selectedSupplierId == -1) {
            showError("Select a supplier from the table first.");
            return;
        }
        if (txtName.getText().trim().isEmpty()) {
            showError("Supplier Name cannot be empty.");
            return;
        }
        if (showConfirm("Update selected supplier information?")) {
            String sql = "UPDATE suppliers SET supplier_name=?, contact_person=?, phone=?, address=? WHERE supplier_id=?";
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement pst = con.prepareStatement(sql)) {
                pst.setString(1, txtName.getText().trim());
                pst.setString(2, txtContact.getText().trim());
                pst.setString(3, txtPhone.getText().trim());
                pst.setString(4, txtAddress.getText().trim());
                pst.setInt(5, selectedSupplierId);
                pst.executeUpdate();
                showSuccess("Supplier updated successfully!");
                clearForm();
                loadData("");
            } catch (SQLException ex) {
                showError("Database Error: " + ex.getMessage());
            }
        }
    }

    private void deleteSupplier() {
        if (selectedSupplierId == -1) {
            showError("Select a supplier from the table to delete.");
            return;
        }
        if (showConfirm("Are you sure you want to delete this supplier?")) {
            String sql = "DELETE FROM suppliers WHERE supplier_id=?";
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement pst = con.prepareStatement(sql)) {
                pst.setInt(1, selectedSupplierId);
                pst.executeUpdate();
                showSuccess("Supplier deleted successfully!");
                clearForm();
                loadData("");
            } catch (SQLException ex) {
                showError("Database Error: " + ex.getMessage());
            }
        }
    }

    @Override
    public void clearForm() {
        selectedSupplierId = -1;
        txtName.setText("");
        txtContact.setText("");
        txtPhone.setText("");
        txtAddress.setText("");
        txtSearch.setText("");
        tblSuppliers.clearSelection();
    }
}