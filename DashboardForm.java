import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class DashboardForm extends JFrame {
    private JPanel mainPanel;
    private String fullName;
    private String role;

    public DashboardForm(String fullName, String role) {
        this.fullName = fullName;
        this.role = role;

        setTitle("Inventory Management System - " + role + " Panel");
        setSize(1100, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Sidebar Panel
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(230, 650));
        sidebar.setBackground(new Color(33, 37, 41));
        sidebar.setLayout(new GridLayout(10, 1, 0, 8));
        sidebar.setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 10));

        JLabel lblTitle = new JLabel("INVENTORY SYS", SwingConstants.CENTER);
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 20));
        sidebar.add(lblTitle);

        JButton btnDashboard = createSidebarButton("Dashboard Overview");
        JButton btnProducts = createSidebarButton("Products Module");
        JButton btnCategories = createSidebarButton("Categories Module");
        JButton btnSuppliers = createSidebarButton("Suppliers Module");
        JButton btnStock = createSidebarButton("Stock Transactions");
        JButton btnReports = createSidebarButton("Inventory Reports");
        JButton btnLogout = createSidebarButton("Logout");
        btnLogout.setBackground(new Color(220, 53, 69));

        sidebar.add(btnDashboard);
        sidebar.add(btnProducts);
        sidebar.add(btnCategories);
        sidebar.add(btnSuppliers);
        sidebar.add(btnStock);
        sidebar.add(btnReports);
        sidebar.add(new JLabel()); // Spacer
        sidebar.add(btnLogout);
        add(sidebar, BorderLayout.WEST);

        // Staff Role Restrictions
        if (role.equalsIgnoreCase("Staff")) {
            btnReports.setEnabled(false);
            btnReports.setToolTipText("Admin access required");
            btnSuppliers.setEnabled(false);
            btnSuppliers.setToolTipText("Admin access required");
        }

        mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(248, 249, 250));
        add(mainPanel, BorderLayout.CENTER);

        showDashboardHome();

        btnDashboard.addActionListener(e -> showDashboardHome());
        btnProducts.addActionListener(e -> switchPanel(new ProductsPanel()));
        btnCategories.addActionListener(e -> switchPanel(new CategoriesPanel()));
        btnSuppliers.addActionListener(e -> switchPanel(new SuppliersPanel()));
        btnStock.addActionListener(e -> switchPanel(new StockTransactionsPanel()));
        btnReports.addActionListener(e -> switchPanel(new InventoryReportsPanel()));

        btnLogout.addActionListener(e -> {
            int choice = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?", "Confirm Logout", JOptionPane.YES_NO_OPTION);
            if (choice == JOptionPane.YES_OPTION) {
                new Loginform().setVisible(true);
                dispose();
            }
        });
    }

    private JButton createSidebarButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Arial", Font.BOLD, 13));
        btn.setBackground(new Color(52, 58, 64));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        return btn;
    }

    private void showDashboardHome() {
        mainPanel.removeAll();
        mainPanel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        JPanel topBanner = new JPanel(new BorderLayout());
        topBanner.setBackground(Color.WHITE);
        topBanner.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(222, 226, 230)),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        JLabel lblWelcome = new JLabel("Welcome back, " + fullName + "!");
        lblWelcome.setFont(new Font("Arial", Font.BOLD, 24));
        JLabel lblRoleInfo = new JLabel("Access Level: " + role.toUpperCase() + " | Small Business Inventory Control");
        lblRoleInfo.setFont(new Font("Arial", Font.PLAIN, 14));
        lblRoleInfo.setForeground(Color.GRAY);

        topBanner.add(lblWelcome, BorderLayout.NORTH);
        topBanner.add(lblRoleInfo, BorderLayout.SOUTH);
        mainPanel.add(topBanner, BorderLayout.NORTH);

        // Live Database Summary Cards
        int totalProducts = 0, totalCategories = 0, totalSuppliers = 0, lowStockCount = 0;
        try (Connection con = DBConnection.getConnection()) {
            ResultSet rs1 = con.prepareStatement("SELECT COUNT(*) FROM products").executeQuery();
            if (rs1.next()) totalProducts = rs1.getInt(1);

            ResultSet rs2 = con.prepareStatement("SELECT COUNT(*) FROM categories").executeQuery();
            if (rs2.next()) totalCategories = rs2.getInt(1);

            ResultSet rs3 = con.prepareStatement("SELECT COUNT(*) FROM suppliers").executeQuery();
            if (rs3.next()) totalSuppliers = rs3.getInt(1);

            ResultSet rs4 = con.prepareStatement("SELECT COUNT(*) FROM products WHERE stock_quantity <= 5").executeQuery();
            if (rs4.next()) lowStockCount = rs4.getInt(1);
        } catch (SQLException ignored) {}

        JPanel cardsGrid = new JPanel(new GridLayout(2, 2, 20, 20));
        cardsGrid.setBackground(new Color(248, 249, 250));
        cardsGrid.setBorder(BorderFactory.createEmptyBorder(25, 0, 0, 0));

        cardsGrid.add(createStatCard("TOTAL PRODUCTS", String.valueOf(totalProducts), new Color(13, 110, 253)));
        cardsGrid.add(createStatCard("TOTAL CATEGORIES", String.valueOf(totalCategories), new Color(25, 135, 84)));
        cardsGrid.add(createStatCard("ACTIVE SUPPLIERS", String.valueOf(totalSuppliers), new Color(111, 66, 193)));
        cardsGrid.add(createStatCard("LOW STOCK ALERTS (<= 5)", String.valueOf(lowStockCount), new Color(220, 53, 69)));

        mainPanel.add(cardsGrid, BorderLayout.CENTER);
        mainPanel.revalidate();
        mainPanel.repaint();
    }

    private JPanel createStatCard(String title, String value, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 6, 0, 0, accentColor),
                BorderFactory.createEmptyBorder(20, 25, 20, 25)
        ));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 14));
        lblTitle.setForeground(Color.DARK_GRAY);

        JLabel lblValue = new JLabel(value);
        lblValue.setFont(new Font("Arial", Font.BOLD, 38));
        lblValue.setForeground(accentColor);

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(lblValue, BorderLayout.CENTER);
        return card;
    }

    private void switchPanel(JPanel panel) {
        mainPanel.removeAll();
        mainPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        mainPanel.add(panel, BorderLayout.CENTER);
        mainPanel.revalidate();
        mainPanel.repaint();
    }
}