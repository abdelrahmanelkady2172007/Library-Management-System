import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

// ── Borrow Panel ─────────────────────────────────────────────────────────────
class BorrowPanel extends JPanel {

    private final LibraryService service;
    private final User           currentUser;

    public BorrowPanel(LibraryService service, User currentUser) {
        this.service     = service;
        this.currentUser = currentUser;
        setBackground(UITheme.BG_DARK);
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        buildUI();
    }

    private void buildUI() {
        JLabel title = UITheme.sectionLabel("Borrow a Book");
        title.setFont(UITheme.FONT_TITLE);
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        JPanel card = UITheme.card();
        card.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        JTextField bookIdField = new JTextField();
        JTextField userIdField = new JTextField();
        styleField(bookIdField);
        styleField(userIdField);

        JLabel statusLbl = new JLabel("", SwingConstants.LEFT);
        statusLbl.setFont(UITheme.FONT_SMALL);

        addRow(card, gbc, 0, "Book ID  (e.g. B001)", bookIdField);
        addRow(card, gbc, 2, "User ID  (e.g. U1)",   userIdField);

        gbc.gridy = 4;
        gbc.insets = new Insets(16, 0, 6, 0);
        JButton btn = UITheme.primaryButton("Confirm Borrow");
        btn.setPreferredSize(new Dimension(380, 36));
        card.add(btn, gbc);

        gbc.gridy = 5;
        gbc.insets = new Insets(4, 0, 0, 0);
        card.add(statusLbl, gbc);

        btn.addActionListener(e -> {
            String bookId = bookIdField.getText().trim();
            String userId = userIdField.getText().trim();

            if (bookId.isEmpty() || userId.isEmpty()) {
                setStatus(statusLbl, "Please fill in both fields.", false);
                return;
            }

            String result = service.borrowBook(bookId, userId);
            if (result.startsWith("OK:")) {
                String txId = result.substring(3);
                setStatus(statusLbl, "Borrowed! Transaction ID: " + txId, true);
                bookIdField.setText("");
                userIdField.setText("");
            } else {
                setStatus(statusLbl, result, false);
            }
        });

        // Book list hint
        JLabel hint = UITheme.mutedLabel("Tip: Go to the Books tab to find Book IDs.");
        hint.setBorder(BorderFactory.createEmptyBorder(16, 0, 0, 0));

        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        center.add(card, BorderLayout.NORTH);
        center.add(hint, BorderLayout.SOUTH);

        add(title, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
    }

    private void setStatus(JLabel lbl, String msg, boolean success) {
        lbl.setText(msg);
        lbl.setForeground(success ? UITheme.SUCCESS : UITheme.DANGER);
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int y, String label, JTextField field) {
        gbc.gridy  = y;
        gbc.insets = new Insets(8, 0, 2, 0);
        panel.add(UITheme.mutedLabel(label), gbc);
        gbc.gridy  = y + 1;
        gbc.insets = new Insets(0, 0, 4, 0);
        field.setPreferredSize(new Dimension(380, 34));
        panel.add(field, gbc);
    }

    private void styleField(JTextField f) {
        f.setFont(UITheme.FONT_BODY);
        f.setForeground(UITheme.TEXT_PRIMARY);
        f.setBackground(UITheme.INPUT_BG);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER),
            BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
    }
}

// ── Return Panel ─────────────────────────────────────────────────────────────
class ReturnPanel extends JPanel {

    private final LibraryService service;

    public ReturnPanel(LibraryService service) {
        this.service = service;
        setBackground(UITheme.BG_DARK);
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        buildUI();
    }

    private void buildUI() {
        JLabel title = UITheme.sectionLabel("Return a Book");
        title.setFont(UITheme.FONT_TITLE);
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        JPanel card = UITheme.card();
        card.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        JTextField txField = new JTextField();
        txField.setFont(UITheme.FONT_BODY);
        txField.setForeground(UITheme.TEXT_PRIMARY);
        txField.setBackground(UITheme.INPUT_BG);
        txField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER),
            BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));

        JLabel statusLbl = new JLabel("", SwingConstants.LEFT);
        statusLbl.setFont(UITheme.FONT_SMALL);

        gbc.gridy  = 0; gbc.insets = new Insets(8, 0, 2, 0);
        card.add(UITheme.mutedLabel("Transaction ID  (shown after borrowing)"), gbc);
        gbc.gridy  = 1; gbc.insets = new Insets(0, 0, 4, 0);
        txField.setPreferredSize(new Dimension(380, 34));
        card.add(txField, gbc);

        gbc.gridy  = 2; gbc.insets = new Insets(16, 0, 6, 0);
        JButton btn = UITheme.primaryButton("Confirm Return");
        btn.setPreferredSize(new Dimension(380, 36));
        card.add(btn, gbc);

        gbc.gridy = 3; gbc.insets = new Insets(4, 0, 0, 0);
        card.add(statusLbl, gbc);

        btn.addActionListener(e -> {
            String txId = txField.getText().trim();
            if (txId.isEmpty()) {
                statusLbl.setForeground(UITheme.DANGER);
                statusLbl.setText("Please enter a Transaction ID.");
                return;
            }
            String err = service.returnBook(txId);
            if (err == null) {
                statusLbl.setForeground(UITheme.SUCCESS);
                statusLbl.setText("Book returned successfully.");
                txField.setText("");
            } else {
                statusLbl.setForeground(UITheme.DANGER);
                statusLbl.setText(err);
            }
        });

        JLabel hint = UITheme.mutedLabel("Tip: Check the Loans tab to find Transaction IDs.");
        hint.setBorder(BorderFactory.createEmptyBorder(16, 0, 0, 0));

        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        center.add(card, BorderLayout.NORTH);
        center.add(hint, BorderLayout.SOUTH);

        add(title, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
    }
}

// ── Users Panel ───────────────────────────────────────────────────────────────
class UsersPanel extends JPanel {

    private final LibraryService  service;
    private DefaultTableModel model;

    public UsersPanel(LibraryService service) {
        this.service = service;
        setBackground(UITheme.BG_DARK);
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        buildUI();
    }

    private void buildUI() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));

        JLabel title = UITheme.sectionLabel("Members");
        title.setFont(UITheme.FONT_TITLE);

        JButton addBtn = UITheme.primaryButton("+ Add Member");
        addBtn.setPreferredSize(new Dimension(130, 34));
        addBtn.addActionListener(e -> showAddDialog());

        header.add(title, BorderLayout.WEST);
        header.add(addBtn, BorderLayout.EAST);

        String[] cols = {"User ID", "Name", "Email", "Role"};
        model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = HomePanel.buildStyledTable(new Object[0][0], cols);
        table.setModel(model);
        refreshTable();

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(UITheme.BG_CARD);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));

        add(header, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
    }

    private void refreshTable() {
        model.setRowCount(0);
        for (User u : service.getAllUsers())
            model.addRow(new Object[]{u.getUserId(), u.getName(), u.getEmail(), u.getRole()});
    }

    private void showAddDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Add Member", true);
        dialog.setSize(400, 320);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(UITheme.BG_CARD);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(4, 0, 4, 0);
        gbc.weightx = 1.0;

        JTextField nameField  = new JTextField();
        JTextField emailField = new JTextField();
        JTextField passField  = new JTextField();
        JTextField[] fields   = {nameField, emailField, passField};
        String[]  labels      = {"Full Name *", "Email *", "Password * (min 4 chars)"};

        for (int i = 0; i < labels.length; i++) {
            gbc.gridy = i * 2;
            panel.add(UITheme.mutedLabel(labels[i]), gbc);
            gbc.gridy = i * 2 + 1;
            fields[i].setFont(UITheme.FONT_BODY);
            fields[i].setForeground(UITheme.TEXT_PRIMARY);
            fields[i].setBackground(UITheme.INPUT_BG);
            fields[i].setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)
            ));
            fields[i].setPreferredSize(new Dimension(350, 32));
            panel.add(fields[i], gbc);
        }

        String[] roles = {"MEMBER", "LIBRARIAN", "ADMIN"};
        JComboBox<String> roleBox = new JComboBox<>(roles);
        roleBox.setBackground(UITheme.INPUT_BG);
        roleBox.setForeground(UITheme.TEXT_PRIMARY);
        roleBox.setFont(UITheme.FONT_BODY);

        gbc.gridy = 6; panel.add(UITheme.mutedLabel("Role"), gbc);
        gbc.gridy = 7; panel.add(roleBox, gbc);

        JLabel errorLbl = new JLabel("", SwingConstants.LEFT);
        errorLbl.setFont(UITheme.FONT_SMALL);
        errorLbl.setForeground(UITheme.DANGER);
        gbc.gridy = 8; gbc.insets = new Insets(6, 0, 2, 0);
        panel.add(errorLbl, gbc);

        JButton save = UITheme.primaryButton("Add Member");
        save.setPreferredSize(new Dimension(350, 34));
        gbc.gridy = 9; gbc.insets = new Insets(4, 0, 0, 0);
        panel.add(save, gbc);

        save.addActionListener(e -> {
            String err = service.addUser(
                nameField.getText().trim(),
                emailField.getText().trim(),
                passField.getText().trim(),
                (String) roleBox.getSelectedItem()
            );
            if (err != null) {
                errorLbl.setText(err);
            } else {
                refreshTable();
                dialog.dispose();
                UITheme.showSuccess(this, "Member added.");
            }
        });

        dialog.setContentPane(panel);
        dialog.setVisible(true);
    }
}

// ── Loans Panel ───────────────────────────────────────────────────────────────
class LoansPanel extends JPanel {

    private final LibraryService  service;
    private DefaultTableModel model;

    public LoansPanel(LibraryService service) {
        this.service = service;
        setBackground(UITheme.BG_DARK);
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        buildUI();
    }

    private void buildUI() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));

        JLabel title = UITheme.sectionLabel("Active Loans");
        title.setFont(UITheme.FONT_TITLE);

        JButton refreshBtn = UITheme.primaryButton("Refresh");
        refreshBtn.setPreferredSize(new Dimension(90, 34));
        refreshBtn.addActionListener(e -> refreshTable());

        header.add(title, BorderLayout.WEST);
        header.add(refreshBtn, BorderLayout.EAST);

        String[] cols = {"Transaction ID", "Book ID", "User ID", "Borrow Date", "Due Date", "Status"};
        model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = HomePanel.buildStyledTable(new Object[0][0], cols);
        table.setModel(model);
        refreshTable();

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(UITheme.BG_CARD);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));

        JLabel note = UITheme.mutedLabel("Copy the Transaction ID from here to return a book.");
        note.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));

        add(header, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(note, BorderLayout.SOUTH);
    }

    private void refreshTable() {
        model.setRowCount(0);
        for (BorrowRecord r : service.getAllRecords()) {
            if (!r.isReturned()) {
                String status = r.isOverdue() ? "OVERDUE" : "Active";
                model.addRow(new Object[]{
                    r.getTxId(), r.getBookId(), r.getUserId(),
                    r.getBorrowDate(), r.getDueDate(), status
                });
            }
        }
    }
}
