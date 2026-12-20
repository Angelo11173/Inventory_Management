import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class InventoryReportsPanel extends Abstractodulepanel {
    private JTable tblReport;
    private DefaultTableModel model;
    private JLabel lblTotalValuation, lblTotalItems;
    private JComboBox<String> cmbFilter;

    public InventoryReportsPanel() {
        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        setBackground(new Color(248, 249, 250));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(248, 249, 250));
        JLabel lblTitle = new JLabel("Inventory Valuation & Stock Status Report");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 22));
        headerPanel.add(lblTitle, BorderLayout.WEST);

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        filterPanel.setBackground(new Color(248, 249, 250));
        filterPanel.add(new JLabel("Filter Status:"));
        cmbFilter = new JComboBox<>(new String[]{"All Products", "Low Stock Only (<= 5)"});
        JButton btnRefresh = createStyledButton("Refresh", ACCENT_BLUE, Color.WHITE);
        filterPanel.add(cmbFilter);
        filterPanel.add(btnRefresh);
        headerPanel.add(filterPanel, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        model = new DefaultTableModel(new String[]{"Product ID", "Product Name", "Category", "Supplier", "Unit Price", "Current Stock", "Total Value", "Stock Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblReport = new JTable(model);
        tblReport.setRowHeight(26);
        tblReport.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        add(new JScrollPane(tblReport), BorderLayout.CENTER);

        JPanel footerPanel = new JPanel(new BorderLayout());
        footerPanel.setBackground(Color.WHITE);
        footerPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(222, 226, 230)),
                BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));

        lblTotalItems = new JLabel("Total Units in Inventory: 0");
        lblTotalItems.setFont(new Font("Arial", Font.BOLD, 15));

        lblTotalValuation = new JLabel("Total Inventory Valuation: ₱0.00");
        lblTotalValuation.setFont(new Font("Arial", Font.BOLD, 18));
        lblTotalValuation.setForeground(new Color(25, 135, 84));

        footerPanel.add(lblTotalItems, BorderLayout.WEST);
        footerPanel.add(lblTotalValuation, BorderLayout.EAST);
        add(footerPanel, BorderLayout.SOUTH);

        cmbFilter.addActionListener(e -> loadData(cmbFilter.getSelectedItem().toString()));
        btnRefresh.addActionListener(e -> loadData(cmbFilter.getSelectedItem().toString()));

        loadData("All Products");
    }

    @Override
    public void loadData(String filterType) {
        model.setRowCount(0);
        double grandValuation = 0;
        int totalUnits = 0;

        String sql = "SELECT p.product_id, p.product_name, c.category_name, s.supplier_name, p.price, p.stock_quantity " +
                     "FROM products p LEFT JOIN categories c ON p.category_id = c.category_id " +
                     "LEFT JOIN suppliers s ON p.supplier_id = s.supplier_id ";
        if (filterType.contains("Low Stock")) {
            sql += "WHERE p.stock_quantity <= 5 ";
        }
        sql += "ORDER BY p.stock_quantity ASC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                double price = rs.getDouble("price");
                int stock = rs.getInt("stock_quantity");
                double itemValuation = price * stock;
                grandValuation += itemValuation;
                totalUnits += stock;

                String status = (stock == 0) ? "OUT OF STOCK" : (stock <= 5) ? "LOW STOCK" : "IN STOCK";

                model.addRow(new Object[]{
                    rs.getInt("product_id"),
                    rs.getString("product_name"),
                    rs.getString("category_name"),
                    rs.getString("supplier_name"),
                    String.format("₱%.2f", price),
                    stock,
                    String.format("₱%.2f", itemValuation),
                    status
                });
            }
            lblTotalItems.setText("Total Units Listed: " + totalUnits);
            lblTotalValuation.setText(String.format("Total Inventory Valuation: ₱%.2f", grandValuation));
        } catch (SQLException ex) {
            showError("Error generating inventory report: " + ex.getMessage());
        }
    }

    @Override
    public void clearForm() {}
}
