import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class BooksPanel extends JPanel {

    private final LibraryService  service;
    private DefaultTableModel model;
    private JTextField        searchField;

    public BooksPanel(LibraryService service) {
        this.service = service;
        setBackground(UITheme.BG_DARK);
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        buildUI();
    }

    private void buildUI() {
        // Header
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));

        JLabel title = UITheme.sectionLabel("Books");
        title.setFont(UITheme.FONT_TITLE);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        controls.setOpaque(false);

        searchField = UITheme.styledField("Search by title, author or genre...");
        searchField.setPreferredSize(new Dimension(240, 34));

        JButton searchBtn = UITheme.primaryButton("Search");
        searchBtn.setPreferredSize(new Dimension(80, 34));

        JButton clearBtn = new JButton("Clear");
        clearBtn.setFont(UITheme.FONT_SMALL);
        clearBtn.setForeground(UITheme.TEXT_SECONDARY);
        clearBtn.setBackground(UITheme.BG_CARD);
        clearBtn.setFocusPainted(false);
        clearBtn.setPreferredSize(new Dimension(60, 34));

        JButton addBtn = UITheme.primaryButton("+ Add Book");
        addBtn.setPreferredSize(new Dimension(110, 34));

        Runnable doSearch = () -> {
            String q = searchField.getText();
            if (q.equals("Search by title, author or genre...")) q = "";
            refreshTable(service.searchBooks(q));
        };

        searchField.addActionListener(e -> doSearch.run());
        searchBtn.addActionListener(e -> doSearch.run());
        clearBtn.addActionListener(e -> { searchField.setText(""); refreshTable(service.getAllBooks()); });
        addBtn.addActionListener(e -> showAddDialog());

        controls.add(searchField);
        controls.add(searchBtn);
        controls.add(clearBtn);
        controls.add(addBtn);

        header.add(title, BorderLayout.WEST);
        header.add(controls, BorderLayout.EAST);

        // Table
        String[] cols = {"ID", "Title", "Author", "Genre", "ISBN", "Available", "Total", "Year"};
        model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = HomePanel.buildStyledTable(new Object[0][0], cols);
        table.setModel(model);
        refreshTable(service.getAllBooks());

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(UITheme.BG_CARD);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));

        JLabel countLbl = UITheme.mutedLabel(service.getBookCount() + " books total");
        countLbl.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));

        add(header, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(countLbl, BorderLayout.SOUTH);
    }

    private void refreshTable(List<Book> books) {
        model.setRowCount(0);
        for (Book b : books) {
            model.addRow(new Object[]{
                b.getBookId(), b.getTitle(), b.getAuthor(), b.getGenre(),
                b.getIsbn(), b.getAvailableCopies(), b.getTotalCopies(), b.getYear()
            });
        }
    }

    private void showAddDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Add New Book", true);
        dialog.setSize(420, 440);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(UITheme.BG_CARD);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(4, 0, 4, 0);
        gbc.weightx = 1.0;

        String[] labels   = {"Title *", "Author *", "Genre", "ISBN", "Publisher", "Copies *", "Year *"};
        JTextField[] fields = new JTextField[labels.length];

        for (int i = 0; i < labels.length; i++) {
            gbc.gridy = i * 2;
            panel.add(UITheme.mutedLabel(labels[i]), gbc);
            gbc.gridy = i * 2 + 1;
            fields[i] = new JTextField();
            fields[i].setFont(UITheme.FONT_BODY);
            fields[i].setForeground(UITheme.TEXT_PRIMARY);
            fields[i].setBackground(UITheme.INPUT_BG);
            fields[i].setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)
            ));
            fields[i].setPreferredSize(new Dimension(370, 32));
            panel.add(fields[i], gbc);
        }

        // Set defaults
        fields[5].setText("1");
        fields[6].setText(String.valueOf(java.time.LocalDate.now().getYear()));

        JLabel errorLbl = new JLabel("", SwingConstants.CENTER);
        errorLbl.setFont(UITheme.FONT_SMALL);
        errorLbl.setForeground(UITheme.DANGER);
        gbc.gridy = labels.length * 2;
        gbc.insets = new Insets(6, 0, 2, 0);
        panel.add(errorLbl, gbc);

        JButton save = UITheme.primaryButton("Add Book");
        save.setPreferredSize(new Dimension(370, 36));
        gbc.gridy = labels.length * 2 + 1;
        gbc.insets = new Insets(4, 0, 0, 0);
        panel.add(save, gbc);

        save.addActionListener(e -> {
            try {
                int copies = Integer.parseInt(fields[5].getText().trim());
                int year   = Integer.parseInt(fields[6].getText().trim());
                // fields: Title, Author, Genre, ISBN, Publisher, Copies, Year
                String err = service.addBook(
                    fields[0].getText().trim(), fields[1].getText().trim(),
                    fields[2].getText().trim(), fields[3].getText().trim(),
                    copies, fields[4].getText().trim(), year
                );
                // Note: service signature is (title, author, genre, isbn, copies, publisher, year)
                if (err != null) {
                    errorLbl.setText(err);
                } else {
                    refreshTable(service.getAllBooks());
                    dialog.dispose();
                    UITheme.showSuccess(this, "Book added successfully.");
                }
            } catch (NumberFormatException ex) {
                errorLbl.setText("Copies and Year must be numbers.");
            }
        });

        dialog.setContentPane(panel);
        dialog.setVisible(true);
    }
}
