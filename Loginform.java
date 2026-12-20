import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class Loginform extends JFrame {
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JComboBox<String> cmbRole;

    public Loginform() {
        setTitle("Inventory Management System - Login");
        setSize(400, 340);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);
        setResizable(false);

        JLabel lblTitle = new JLabel("INVENTORY MANAGEMENT SYSTEM", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 15));
        lblTitle.setBounds(20, 20, 360, 30);
        add(lblTitle);

        // Role Selection (Admin or Staff)
        JLabel lblRole = new JLabel("Login As:");
        lblRole.setBounds(50, 75, 100, 25);
        add(lblRole);

        String[] roles = {"Admin", "Staff"};
        cmbRole = new JComboBox<>(roles);
        cmbRole.setBounds(150, 75, 180, 25);
        add(cmbRole);

        JLabel lblUser = new JLabel("Username:");
        lblUser.setBounds(50, 115, 100, 25);
        add(lblUser);

        txtUsername = new JTextField();
        txtUsername.setBounds(150, 115, 180, 25);
        add(txtUsername);

        JLabel lblPass = new JLabel("Password:");
        lblPass.setBounds(50, 155, 100, 25);
        add(lblPass);

        txtPassword = new JPasswordField();
        txtPassword.setBounds(150, 155, 180, 25);
        add(txtPassword);

        JButton btnLogin = new JButton("Login");
        btnLogin.setBounds(150, 205, 85, 30);
        add(btnLogin);

        JButton btnClear = new JButton("Clear");
        btnClear.setBounds(245, 205, 85, 30);
        add(btnClear);

        btnClear.addActionListener(e -> {
            txtUsername.setText("");
            txtPassword.setText("");
            cmbRole.setSelectedIndex(0);
        });

        btnLogin.addActionListener(e -> login());
        getRootPane().setDefaultButton(btnLogin);
    }

    private void login() {
        String selectedRole = cmbRole.getSelectedItem().toString();
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter username and password.", "Missing Input", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // I-check ang username, password, ug role sa database
        String sql = "SELECT * FROM users WHERE username = ? AND password = ? AND LOWER(role) = LOWER(?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, username);
            pst.setString(2, password);
            pst.setString(3, selectedRole);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                String name = rs.getString("full_name");
                String role = rs.getString("role");
                
                JOptionPane.showMessageDialog(this, "Welcome, " + name + " (" + role + ")!", "Login Success", JOptionPane.INFORMATION_MESSAGE);
                
                // Pwede nimo ni i-separate kung lahi ang AdminDashboard ug StaffDashboard
                new DashboardForm(name, role).setVisible(true);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid credentials or you do not have " + selectedRole + " access.", "Access Denied", JOptionPane.ERROR_MESSAGE);
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Loginform().setVisible(true));
    }
}
