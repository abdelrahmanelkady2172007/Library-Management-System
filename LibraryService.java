import javax.swing.*;
import java.awt.*;

public class HomePanel extends JPanel {

    public HomePanel(User user, LibraryService service) {
        setBackground(UITheme.BG_DARK);
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        // Header
        JLabel greeting = new JLabel("Welcome, " + user.getName());
        greeting.setFont(UITheme.FONT_TITLE);
        greeting.setForeground(UITheme.TEXT_PRIMARY);
        greeting.setBorder(BorderFactory.createEmptyBorder(0, 0, 6, 0));

        JLabel subtitle = UITheme.mutedLabel("Library overview");

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(greeting, BorderLayout.NORTH);
        header.add(subtitle, BorderLayout.SOUTH);
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        // Stats
        JPanel statsRow = new JPanel(new GridLayout(1, 4, 12, 0));
        statsRow.setOpaque(false);
        statsRow.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        statsRow.add(UITheme.statCard(String.valueOf(service.getBookCount()),      "Total Books",    UITheme.ACCENT));
        statsRow.add(UITheme.statCard(String.valueOf(service.getUserCount()),      "Members",        UITheme.SUCCESS));
        statsRow.add(UITheme.statCard(String.valueOf(service.getActiveLoansCount()), "Active Loans", UITheme.WARNING));
        statsRow.add(UITheme.statCard(String.valueOf(service.getOverdueCount()),   "Overdue",        UITheme.DANGER));

        // Recent books table
        JLabel recentLabel = UITheme.sectionLabel("Recent Books");
        recentLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        String[] cols = {"Title", "Author", "Genre", "Available / Total"};
        Object[][] data = service.getAllBooks().stream()
            .limit(6)
            .map(b -> new Object[]{
                b.getTitle(), b.getAuthor(), b.getGenre(),
                b.getAvailableCopies() + " / " + b.getTotalCopies()
            })
            .toArray(Object[][]::new);

        JTable table = buildStyledTable(data, cols);
        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(UITheme.BG_CARD);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));

        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        center.add(statsRow, BorderLayout.NORTH);

        JPanel tableSection = new JPanel(new BorderLayout());
        tableSection.setOpaque(false);
        tableSection.add(recentLabel, BorderLayout.NORTH);
        tableSection.add(scroll, BorderLayout.CENTER);

        center.add(tableSection, BorderLayout.CENTER);

        add(header, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
    }

    public static JTable buildStyledTable(Object[][] data, String[] cols) {
        JTable table = new JTable(data, cols) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table.setBackground(UITheme.BG_CARD);
        table.setForeground(UITheme.TEXT_PRIMARY);
        table.setFont(UITheme.FONT_BODY);
        table.setRowHeight(34);
        table.setGridColor(UITheme.BORDER);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setSelectionBackground(UITheme.ACCENT);
        table.setSelectionForeground(Color.WHITE);
        table.getTableHeader().setBackground(UITheme.BG_DARK);
        table.getTableHeader().setForeground(UITheme.ACCENT);
        table.getTableHeader().setFont(UITheme.FONT_BOLD);
        return table;
    }
}
