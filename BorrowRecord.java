import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class LoginFrame extends JFrame {

    private final LibraryService service;
    private JTextField    emailField;
    private JPasswordField passField;

    public LoginFrame(LibraryService service) {
        this.service = service;
        setTitle("Library System - Login");
        setSize(420, 320);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);
        buildUI();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG_DARK);
        root.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        // Title
        JLabel title = new JLabel("Library System", SwingConstants.CENTER);
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.ACCENT);
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        // Form
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UITheme.BG_DARK);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(4, 0, 4, 0);
        gbc.weightx = 1.0;

        emailField = UITheme.styledField("Email");
        passField  = UITheme.styledPassword();

        JLabel emailLbl = UITheme.mutedLabel("Email");
        JLabel passLbl  = UITheme.mutedLabel("Password");

        gbc.gridy = 0; form.add(emailLbl, gbc);
        gbc.gridy = 1; emailField.setPreferredSize(new Dimension(320, 36)); form.add(emailField, gbc);
        gbc.gridy = 2; gbc.insets = new Insets(10, 0, 4, 0); form.add(passLbl, gbc);
        gbc.gridy = 3; gbc.insets = new Insets(4, 0, 4, 0); passField.setPreferredSize(new Dimension(320, 36)); form.add(passField, gbc);

        // Status
        JLabel statusLbl = new JLabel("", SwingConstants.CENTER);
        statusLbl.setFont(UITheme.FONT_SMALL);
        statusLbl.setForeground(UITheme.DANGER);

        // Login button
        JButton loginBtn = UITheme.primaryButton("Login");
        loginBtn.setPreferredSize(new Dimension(320, 38));

        gbc.gridy = 4; gbc.insets = new Insets(16, 0, 6, 0); form.add(loginBtn, gbc);
        gbc.gridy = 5; gbc.insets = new Insets(2, 0, 0, 0); form.add(statusLbl, gbc);

        // Hint
        JLabel hint = UITheme.mutedLabel("Default: admin@library.com / admin123");
        hint.setHorizontalAlignment(SwingConstants.CENTER);
        hint.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));

        ActionListener doLogin = e -> login(statusLbl);
        loginBtn.addActionListener(doLogin);
        passField.addActionListener(doLogin);

        root.add(title, BorderLayout.NORTH);
        root.add(form, BorderLayout.CENTER);
        root.add(hint, BorderLayout.SOUTH);
        setContentPane(root);
    }

    private void login(JLabel statusLbl) {
        String email = emailField.getText().trim();
        String pass  = new String(passField.getPassword());

        if (email.isBlank() || email.equals("Email") || pass.isBlank()) {
            statusLbl.setText("Please fill in all fields.");
            return;
        }

        User user = service.login(email, pass);
        if (user != null) {
            new DashboardFrame(user, service).setVisible(true);
            dispose();
        } else {
            statusLbl.setText("Wrong email or password.");
            passField.setText("");
        }
    }
}
