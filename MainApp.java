import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;

public class UITheme {

    // Colors
    public static final Color BG_DARK        = new Color(30, 30, 30);
    public static final Color BG_CARD        = new Color(45, 45, 45);
    public static final Color BG_SIDEBAR     = new Color(25, 25, 25);
    public static final Color ACCENT         = new Color(70, 130, 180);   // steel blue
    public static final Color TEXT_PRIMARY   = new Color(230, 230, 230);
    public static final Color TEXT_SECONDARY = new Color(160, 160, 160);
    public static final Color SUCCESS        = new Color(60, 160, 80);
    public static final Color DANGER         = new Color(190, 60, 60);
    public static final Color WARNING        = new Color(200, 150, 40);
    public static final Color BORDER         = new Color(70, 70, 70);
    public static final Color INPUT_BG       = new Color(50, 50, 50);

    // Fonts - plain and simple
    public static final Font FONT_TITLE   = new Font("SansSerif", Font.BOLD, 22);
    public static final Font FONT_HEADING = new Font("SansSerif", Font.BOLD, 15);
    public static final Font FONT_BODY    = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONT_SMALL   = new Font("SansSerif", Font.PLAIN, 12);
    public static final Font FONT_BOLD    = new Font("SansSerif", Font.BOLD, 13);

    public static void applyGlobalTheme() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {}

        UIManager.put("Panel.background",           BG_DARK);
        UIManager.put("Label.foreground",           TEXT_PRIMARY);
        UIManager.put("Label.font",                 FONT_BODY);
        UIManager.put("Button.font",                FONT_BOLD);
        UIManager.put("TextField.font",             FONT_BODY);
        UIManager.put("PasswordField.font",         FONT_BODY);
        UIManager.put("Table.font",                 FONT_BODY);
        UIManager.put("TableHeader.font",           FONT_BOLD);
        UIManager.put("Table.background",           BG_CARD);
        UIManager.put("Table.foreground",           TEXT_PRIMARY);
        UIManager.put("Table.gridColor",            BORDER);
        UIManager.put("Table.selectionBackground",  ACCENT);
        UIManager.put("Table.selectionForeground",  Color.WHITE);
        UIManager.put("TableHeader.background",     BG_DARK);
        UIManager.put("TableHeader.foreground",     ACCENT);
        UIManager.put("ScrollPane.background",      BG_DARK);
        UIManager.put("ScrollBar.background",       BG_DARK);
        UIManager.put("OptionPane.background",      BG_CARD);
        UIManager.put("OptionPane.messageForeground", TEXT_PRIMARY);
    }

    // Simple styled button
    public static JButton primaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BOLD);
        btn.setForeground(Color.WHITE);
        btn.setBackground(ACCENT);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public static JButton dangerButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BOLD);
        btn.setForeground(Color.WHITE);
        btn.setBackground(DANGER);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    // Styled text field
    public static JTextField styledField(String placeholder) {
        JTextField field = new JTextField(placeholder);
        field.setFont(FONT_BODY);
        field.setForeground(TEXT_SECONDARY);
        field.setBackground(INPUT_BG);
        field.setCaretColor(TEXT_PRIMARY);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        // Clear placeholder on focus
        field.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent e) {
                if (field.getText().equals(placeholder)) {
                    field.setText("");
                    field.setForeground(TEXT_PRIMARY);
                }
            }
            public void focusLost(java.awt.event.FocusEvent e) {
                if (field.getText().isBlank()) {
                    field.setText(placeholder);
                    field.setForeground(TEXT_SECONDARY);
                }
            }
        });
        return field;
    }

    public static JPasswordField styledPassword() {
        JPasswordField field = new JPasswordField();
        field.setFont(FONT_BODY);
        field.setForeground(TEXT_PRIMARY);
        field.setBackground(INPUT_BG);
        field.setCaretColor(TEXT_PRIMARY);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        return field;
    }

    // Simple card panel (no custom painting)
    public static JPanel card() {
        JPanel panel = new JPanel();
        panel.setBackground(BG_CARD);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER),
            BorderFactory.createEmptyBorder(16, 16, 16, 16)
        ));
        return panel;
    }

    // Labels
    public static JLabel sectionLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_HEADING);
        lbl.setForeground(TEXT_PRIMARY);
        return lbl;
    }

    public static JLabel mutedLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_SMALL);
        lbl.setForeground(TEXT_SECONDARY);
        return lbl;
    }

    // Stat card - simple version
    public static JPanel statCard(String number, String label, Color color) {
        JPanel card = card();
        card.setLayout(new BorderLayout(0, 4));

        JLabel numLbl = new JLabel(number, SwingConstants.CENTER);
        numLbl.setFont(new Font("SansSerif", Font.BOLD, 28));
        numLbl.setForeground(color);

        JLabel txtLbl = new JLabel(label, SwingConstants.CENTER);
        txtLbl.setFont(FONT_SMALL);
        txtLbl.setForeground(TEXT_SECONDARY);

        card.add(numLbl, BorderLayout.CENTER);
        card.add(txtLbl, BorderLayout.SOUTH);
        return card;
    }

    public static void showSuccess(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "Done", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void showError(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
