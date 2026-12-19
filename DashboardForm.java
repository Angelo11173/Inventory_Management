import javax.swing.*;
import java.awt.*;

public class DashboardForm extends JFrame {
    private JPanel mainPanel;
    private String fullName;
    private String role;

    public DashboardForm(String fullName, String role) {
        this.fullName = fullName;
        this.role = role;

        setTitle("Inventory Management System - Dashboard");
        setSize(1000, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(220, 600));
        sidebar.setBackground(new Color(33, 37, 41));
        sidebar.setLayout(new GridLayout(10, 1, 0, 5));

        JLabel lblTitle = new JLabel("INVENTORY", SwingConstants.CENTER);
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 20));
        sidebar.add(lblTitle);

        JButton btnDashboard = new JButton("Dashboard");
        JButton btnProducts = new JButton("Products");
        JButton btnCategories = new JButton("Categories");
        JButton btnSuppliers = new JButton("Suppliers");
        JButton btnStock = new JButton("Stock Transactions");
        JButton btnReports = new JButton("Inventory Reports");
        JButton btnLogout = new JButton("Logout");

        sidebar.add(btnDashboard);
        sidebar.add(btnProducts);
        sidebar.add(btnCategories);
        sidebar.add(btnSuppliers);
        sidebar.add(btnStock);
        sidebar.add(btnReports);
        sidebar.add(btnLogout);
        add(sidebar, BorderLayout.WEST);

        // Staff restriction
        if (role.equalsIgnoreCase("Staff")) {
            btnReports.setEnabled(false);
            btnSuppliers.setEnabled(false);
        }

        mainPanel = new JPanel(new BorderLayout());
        add(mainPanel, BorderLayout.CENTER);
        showDashboard();

        btnDashboard.addActionListener(e -> showDashboard());
        btnProducts.addActionListener(e -> showModule("Products Module"));
        btnCategories.addActionListener(e -> showModule("Categories Module"));
        btnSuppliers.addActionListener(e -> showModule("Suppliers Module"));
        btnStock.addActionListener(e -> showModule("Stock Transactions"));
        btnReports.addActionListener(e -> showModule("Inventory Reports"));

        btnLogout.addActionListener(e -> {
            int choice = JOptionPane.showConfirmDialog(this, "Logout?", "Logout", JOptionPane.YES_NO_OPTION);
            if (choice == JOptionPane.YES_OPTION) {
                new Loginform().setVisible(true);
                dispose();
            }
        });
    }

    private void showDashboard() {
        mainPanel.removeAll();
        JLabel lbl = new JLabel("Welcome, " + fullName + " (" + role + ")!", SwingConstants.CENTER);
        lbl.setFont(new Font("Arial", Font.BOLD, 24));
        mainPanel.add(lbl, BorderLayout.NORTH);
        mainPanel.revalidate();
        mainPanel.repaint();
    }

    private void showModule(String title) {
        mainPanel.removeAll();
        JLabel lbl = new JLabel(title, SwingConstants.CENTER);
        lbl.setFont(new Font("Arial", Font.BOLD, 24));
        mainPanel.add(lbl, BorderLayout.NORTH);
        mainPanel.revalidate();
        mainPanel.repaint();
    }
}