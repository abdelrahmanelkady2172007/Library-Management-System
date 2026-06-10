import javax.swing.*;
import java.awt.*;

public class DashboardFrame extends JFrame {

    private final User           user;
    private final LibraryService service;
    private final CardLayout     cardLayout = new CardLayout();
    private final JPanel         content    = new JPanel(cardLayout);

    public DashboardFrame(User user, LibraryService service) {
        this.user    = user;
        this.service = service;
        setTitle("Library Management System");
        setSize(1050, 660);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(850, 560));
        buildUI();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG_DARK);
        root.add(buildSidebar(), BorderLayout.WEST);
        root.add(buildContent(), BorderLayout.CENTER);
        setContentPane(root);
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setBackground(UITheme.BG_SIDEBAR);
        sidebar.setPreferredSize(new Dimension(200, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createEmptyBorder(16, 0, 16, 0));

        // App name
        JLabel appName = new JLabel("  Library System");
        appName.setFont(UITheme.FONT_BOLD);
        appName.setForeground(UITheme.ACCENT);
        appName.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));
        appName.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(appName);

        JSeparator sep = new JSeparator();
        sep.setForeground(UITheme.BORDER);
        sep.setMaximumSize(new Dimension(200, 1));
        sidebar.add(sep);
        sidebar.add(Box.createRigidArea(new Dimension(0, 10)));

        // Nav buttons
        String[][] navItems = {
            {"Dashboard", "HOME"},
            {"Books",     "BOOKS"},
            {"Borrow",    "BORROW"},
            {"Return",    "RETURN"},
            {"Members",   "USERS"},
            {"Loans",     "LOANS"},
        };

        ButtonGroup group = new ButtonGroup();
        for (String[] item : navItems) {
            JToggleButton btn = buildNavBtn(item[0], item[1]);
            group.add(btn);
            sidebar.add(btn);
            sidebar.add(Box.createRigidArea(new Dimension(0, 2)));
            if (item[1].equals("HOME")) btn.setSelected(true);
        }

        sidebar.add(Box.createVerticalGlue());

        // User info
        JSeparator sep2 = new JSeparator();
        sep2.setForeground(UITheme.BORDER);
        sep2.setMaximumSize(new Dimension(200, 1));
        sidebar.add(sep2);

        JLabel userLbl = new JLabel("  " + user.getName());
        userLbl.setFont(UITheme.FONT_SMALL);
        userLbl.setForeground(UITheme.TEXT_SECONDARY);
        userLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        userLbl.setBorder(BorderFactory.createEmptyBorder(8, 0, 2, 0));
        sidebar.add(userLbl);

        JLabel roleLbl = new JLabel("  " + user.getRole());
        roleLbl.setFont(UITheme.FONT_SMALL);
        roleLbl.setForeground(UITheme.ACCENT);
        roleLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(roleLbl);

        JButton logoutBtn = new JButton("  Logout");
        logoutBtn.setFont(UITheme.FONT_SMALL);
        logoutBtn.setForeground(UITheme.DANGER);
        logoutBtn.setBackground(UITheme.BG_SIDEBAR);
        logoutBtn.setBorderPainted(false);
        logoutBtn.setFocusPainted(false);
        logoutBtn.setHorizontalAlignment(SwingConstants.LEFT);
        logoutBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        logoutBtn.setMaximumSize(new Dimension(200, 30));
        logoutBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logoutBtn.addActionListener(e -> { new LoginFrame(service).setVisible(true); dispose(); });
        sidebar.add(logoutBtn);

        return sidebar;
    }

    private JToggleButton buildNavBtn(String label, String panelKey) {
        JToggleButton btn = new JToggleButton("  " + label);
        btn.setFont(UITheme.FONT_BODY);
        btn.setForeground(UITheme.TEXT_SECONDARY);
        btn.setBackground(UITheme.BG_SIDEBAR);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(200, 38));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> {
            btn.setForeground(UITheme.ACCENT);
            cardLayout.show(content, panelKey);
        });
        btn.addChangeListener(e -> {
            if (!btn.isSelected()) btn.setForeground(UITheme.TEXT_SECONDARY);
        });
        return btn;
    }

    private JPanel buildContent() {
        content.setBackground(UITheme.BG_DARK);
        content.add(new HomePanel(user, service),  "HOME");
        content.add(new BooksPanel(service),       "BOOKS");
        content.add(new BorrowPanel(service, user),"BORROW");
        content.add(new ReturnPanel(service),      "RETURN");
        content.add(new UsersPanel(service),       "USERS");
        content.add(new LoansPanel(service),       "LOANS");
        cardLayout.show(content, "HOME");
        return content;
    }
}
