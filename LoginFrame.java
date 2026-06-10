import java.util.*;
import java.io.*;
import java.time.LocalDate;

public class LibraryService {

    private List<User>         users   = new ArrayList<>();
    private List<Book>         books   = new ArrayList<>();
    private List<BorrowRecord> records = new ArrayList<>();

    private static final String USERS_FILE   = "data/users.csv";
    private static final String BOOKS_FILE   = "data/books.csv";
    private static final String RECORDS_FILE = "data/records.csv";

    public LibraryService() {
        new File("data").mkdirs();
        loadAll();

        // Add default admin if no users exist
        if (users.isEmpty()) {
            users.add(new User("U1", "Admin", "admin@library.com",
                User.hashPassword("admin123"), "ADMIN"));
            saveUsers();
        }

        // Add sample books if none exist
        if (books.isEmpty()) {
            books.add(new Book("B001", "Clean Code", "Robert C. Martin",
                "Programming", "978-0132350884", 3, "Prentice Hall", 2008));
            books.add(new Book("B002", "The Pragmatic Programmer", "David Thomas",
                "Programming", "978-0135957059", 2, "Addison-Wesley", 2019));
            books.add(new Book("B003", "Introduction to Algorithms", "Thomas H. Cormen",
                "CS", "978-0262046305", 5, "MIT Press", 2022));
            books.add(new Book("B004", "Design Patterns", "Gang of Four",
                "Software Eng", "978-0201633610", 4, "Addison-Wesley", 1994));
            books.add(new Book("B005", "You Don't Know JS", "Kyle Simpson",
                "JavaScript", "978-1491924464", 6, "O'Reilly", 2015));
            saveBooks();
        }
    }

    // ── Auth ──────────────────────────────────────────────────────────────────

    public User login(String email, String password) {
        for (User u : users)
            if (u.getEmail().equals(email) && u.checkPassword(password))
                return u;
        return null;
    }

    // ── Books ─────────────────────────────────────────────────────────────────

    public String addBook(String title, String author, String genre,
                          String isbn, int copies, String publisher, int year) {
        // Validation
        if (title.isBlank() || author.isBlank())
            return "Title and author are required.";
        if (copies <= 0)
            return "Number of copies must be at least 1.";
        if (year < 1000 || year > LocalDate.now().getYear() + 1)
            return "Please enter a valid year.";
        if (!isbn.isBlank() && isbn.replaceAll("[- ]", "").length() < 10)
            return "ISBN must be at least 10 digits.";

        String id = "B" + (System.currentTimeMillis() % 100000);
        books.add(new Book(id, title, author, genre, isbn, copies, publisher, year));
        saveBooks();
        return null; // null = success
    }

    public List<Book> getAllBooks()          { return books; }
    public int        getBookCount()         { return books.size(); }

    public Book findBookById(String id) {
        for (Book b : books) if (b.getBookId().equals(id)) return b;
        return null;
    }

    public List<Book> searchBooks(String query) {
        if (query == null || query.isBlank()) return books;
        String q = query.toLowerCase().trim();
        List<Book> result = new ArrayList<>();
        for (Book b : books)
            if (b.getTitle().toLowerCase().contains(q)
                || b.getAuthor().toLowerCase().contains(q)
                || b.getGenre().toLowerCase().contains(q))
                result.add(b);
        return result;
    }

    // ── Borrow / Return ───────────────────────────────────────────────────────

    public String borrowBook(String bookId, String userId) {
        Book book = findBookById(bookId);
        if (book == null)
            return "Book ID not found: " + bookId;

        User user = findUserById(userId);
        if (user == null)
            return "User ID not found: " + userId;

        if (!book.isAvailable())
            return "No copies available for \"" + book.getTitle() + "\".";

        // Check if this user already has this book borrowed
        for (BorrowRecord r : records)
            if (!r.isReturned() && r.getBookId().equals(bookId) && r.getUserId().equals(userId))
                return user.getName() + " already has this book borrowed.";

        String txId = "TX" + System.currentTimeMillis();
        records.add(new BorrowRecord(txId, bookId, userId, LocalDate.now()));
        book.decrementCopies();
        saveBooks();
        saveRecords();
        return "OK:" + txId; // return the transaction ID on success
    }

    public String returnBook(String txId) {
        for (BorrowRecord r : records) {
            if (r.getTxId().equals(txId)) {
                if (r.isReturned())
                    return "This book was already returned.";
                r.markReturned();
                Book book = findBookById(r.getBookId());
                if (book != null) book.incrementCopies();
                saveBooks();
                saveRecords();
                return null; // success
            }
        }
        return "Transaction ID not found: " + txId;
    }

    public List<BorrowRecord> getAllRecords()    { return records; }
    public int getActiveLoansCount()             {
        int count = 0;
        for (BorrowRecord r : records) if (!r.isReturned()) count++;
        return count;
    }
    public int getOverdueCount() {
        int count = 0;
        for (BorrowRecord r : records) if (r.isOverdue()) count++;
        return count;
    }

    // Get active loans for a specific user
    public List<BorrowRecord> getActiveLoansForUser(String userId) {
        List<BorrowRecord> result = new ArrayList<>();
        for (BorrowRecord r : records)
            if (!r.isReturned() && r.getUserId().equals(userId))
                result.add(r);
        return result;
    }

    // ── Users ─────────────────────────────────────────────────────────────────

    public String addUser(String name, String email, String password, String role) {
        if (name.isBlank() || email.isBlank())
            return "Name and email are required.";
        if (!email.contains("@"))
            return "Please enter a valid email address.";
        if (password.length() < 4)
            return "Password must be at least 4 characters.";

        for (User u : users)
            if (u.getEmail().equalsIgnoreCase(email))
                return "A user with this email already exists.";

        String id = "U" + (System.currentTimeMillis() % 100000);
        users.add(new User(id, name, email, User.hashPassword(password), role));
        saveUsers();
        return null;
    }

    public List<User> getAllUsers()  { return users; }
    public int getUserCount()        { return users.size(); }

    public User findUserById(String id) {
        for (User u : users) if (u.getUserId().equals(id)) return u;
        return null;
    }

    // ── Persistence ───────────────────────────────────────────────────────────

    private void loadAll() {
        loadUsers();
        loadBooks();
        loadRecords();
    }

    private void loadUsers() {
        try (BufferedReader r = new BufferedReader(new FileReader(USERS_FILE))) {
            String line;
            while ((line = r.readLine()) != null)
                if (!line.isBlank()) users.add(User.fromCSV(line));
        } catch (FileNotFoundException ignored) {
            // First run — file doesn't exist yet
        } catch (Exception e) {
            System.err.println("Error loading users: " + e.getMessage());
        }
    }

    private void loadBooks() {
        try (BufferedReader r = new BufferedReader(new FileReader(BOOKS_FILE))) {
            String line;
            while ((line = r.readLine()) != null)
                if (!line.isBlank()) books.add(Book.fromCSV(line));
        } catch (FileNotFoundException ignored) {
        } catch (Exception e) {
            System.err.println("Error loading books: " + e.getMessage());
        }
    }

    private void loadRecords() {
        try (BufferedReader r = new BufferedReader(new FileReader(RECORDS_FILE))) {
            String line;
            while ((line = r.readLine()) != null)
                if (!line.isBlank()) records.add(BorrowRecord.fromCSV(line));
        } catch (FileNotFoundException ignored) {
        } catch (Exception e) {
            System.err.println("Error loading records: " + e.getMessage());
        }
    }

    private void saveUsers() {
        try (PrintWriter w = new PrintWriter(new FileWriter(USERS_FILE))) {
            for (User u : users) w.println(u.toCSV());
        } catch (Exception e) {
            System.err.println("Error saving users: " + e.getMessage());
        }
    }

    private void saveBooks() {
        try (PrintWriter w = new PrintWriter(new FileWriter(BOOKS_FILE))) {
            for (Book b : books) w.println(b.toCSV());
        } catch (Exception e) {
            System.err.println("Error saving books: " + e.getMessage());
        }
    }

    private void saveRecords() {
        try (PrintWriter w = new PrintWriter(new FileWriter(RECORDS_FILE))) {
            for (BorrowRecord r : records) w.println(r.toCSV());
        } catch (Exception e) {
            System.err.println("Error saving records: " + e.getMessage());
        }
    }
}
