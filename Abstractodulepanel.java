import javax.swing.*;
import java.awt.*;

public abstract class Abstractodulepanel extends JPanel {
    protected final Color PRIMARY_COLOR = new Color(33, 37, 41);
    protected final Color ACCENT_BLUE = new Color(13, 110, 253);
    protected final Color ACCENT_GREEN = new Color(25, 135, 84);
    protected final Color ACCENT_ORANGE = new Color(255, 193, 7);
    protected final Color ACCENT_RED = new Color(220, 53, 69);

    public abstract void loadData(String keyword);
    public abstract void clearForm();

    protected JButton createStyledButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Arial", Font.BOLD, 12));
        btn.setPreferredSize(new Dimension(110, 32));
        return btn;
    }

    protected void showSuccess(String message) {
        JOptionPane.showMessageDialog(this, message, "Operation Successful", JOptionPane.INFORMATION_MESSAGE);
    }

    protected void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Validation / System Error", JOptionPane.ERROR_MESSAGE);
    }

    protected boolean showConfirm(String message) {
        int choice = JOptionPane.showConfirmDialog(this, message, "Confirm Action", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        return choice == JOptionPane.YES_OPTION;
    }
}