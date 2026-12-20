import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class Loginform extends JFrame {
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JComboBox<String> cmbRole;
    private JCheckBox chkShowPass;

    public Loginform() {
        setTitle("Inventory Management System - Secure Login");
        setSize(450, 380);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(new BorderLayout());

        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(33, 37, 41));
        headerPanel.setPreferredSize(new Dimension(450, 65));
        headerPanel.setLayout(new GridBagLayout());

        JLabel lblTitle = new JLabel("INVENTORY MANAGEMENT SYSTEM");
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 18));
        headerPanel.add(lblTitle);
        add(headerPanel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(null);
        formPanel.setBackground(Color.WHITE);

        JLabel lblRole = new JLabel("Select Account Role:");
        lblRole.setFont(new Font("Arial", Font.BOLD, 13));
        lblRole.setBounds(50, 25, 150, 25);
        formPanel.add(lblRole);

        cmbRole = new JComboBox<>(new String[]{"Admin", "Staff"});
        cmbRole.setFont(new Font("Arial", Font.PLAIN, 13));
        cmbRole.setBounds(200, 25, 190, 28);
        formPanel.add(cmbRole);

        JLabel lblUser = new JLabel("Username:");
        lblUser.setFont(new Font("Arial", Font.BOLD, 13));
        lblUser.setBounds(50, 70, 150, 25);
        formPanel.add(lblUser);

        txtUsername = new JTextField();
        txtUsername.setFont(new Font("Arial", Font.PLAIN, 13));
        txtUsername.setBounds(200, 70, 190, 28);
        formPanel.add(txtUsername);

        JLabel lblPass = new JLabel("Password:");
        lblPass.setFont(new Font("Arial", Font.BOLD, 13));
        lblPass.setBounds(50, 115, 150, 25);
        formPanel.add(lblPass);

        txtPassword = new JPasswordField();
        txtPassword.setFont(new Font("Arial", Font.PLAIN, 13));
        txtPassword.setBounds(200, 115, 190, 28);
        formPanel.add(txtPassword);

        chkShowPass = new JCheckBox("Show Password");
        chkShowPass.setBackground(Color.WHITE);
        chkShowPass.setFont(new Font("Arial", Font.PLAIN, 12));
        chkShowPass.setBounds(200, 150, 150, 25);
        formPanel.add(chkShowPass);

        JButton btnLogin = new JButton("LOGIN");
        btnLogin.setBackground(new Color(13, 110, 253));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFont(new Font("Arial", Font.BOLD, 13));
        btnLogin.setBounds(200, 195, 90, 35);
        formPanel.add(btnLogin);

        JButton btnClear = new JButton("CLEAR");
        btnClear.setBackground(new Color(108, 117, 125));
        btnClear.setForeground(Color.WHITE);
        btnClear.setFont(new Font("Arial", Font.BOLD, 13));
        btnClear.setBounds(300, 195, 90, 35);
        formPanel.add(btnClear);

        add(formPanel, BorderLayout.CENTER);

        chkShowPass.addActionListener(e -> {
            if (chkShowPass.isSelected()) {
                txtPassword.setEchoChar((char) 0);
            } else {
                txtPassword.setEchoChar('•');
            }
        });

        btnClear.addActionListener(e -> {
            txtUsername.setText("");
            txtPassword.setText("");
            cmbRole.setSelectedIndex(0);
            txtUsername.requestFocus();
        });

        btnLogin.addActionListener(e -> authenticateUser());
        getRootPane().setDefaultButton(btnLogin);
    }

    private void authenticateUser() {
        String selectedRole = cmbRole.getSelectedItem().toString();
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both username and password.", "Input Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String sql = "SELECT * FROM users WHERE username = ? AND password = ? AND LOWER(role) = LOWER(?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, username);
            pst.setString(2, password);
            pst.setString(3, selectedRole);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                String fullName = rs.getString("full_name");
                String role = rs.getString("role");
                JOptionPane.showMessageDialog(this, "Welcome, " + fullName + "!\nLogged in as: " + role, "Login Successful", JOptionPane.INFORMATION_MESSAGE);
                new DashboardForm(fullName, role).setVisible(true);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid credentials or you do not have " + selectedRole + " privileges.", "Access Denied", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database Connection Error:\n" + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Loginform().setVisible(true));
    }
}
