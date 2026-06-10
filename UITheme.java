public class Book {
    private String id, title, author, genre, isbn, publisher;
    private int totalCopies, availableCopies, year;

    public Book(String id, String title, String author, String genre,
                String isbn, int totalCopies, String publisher, int year) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.genre = genre;
        this.isbn = isbn;
        this.totalCopies = totalCopies;
        this.availableCopies = totalCopies;
        this.publisher = publisher;
        this.year = year;
    }

    public Book(String id, String title, String author, String genre,
                String isbn, int totalCopies, int availableCopies, String publisher, int year) {
        this(id, title, author, genre, isbn, totalCopies, publisher, year);
        this.availableCopies = availableCopies;
    }

    public String getBookId()        { return id; }
    public String getTitle()         { return title; }
    public String getAuthor()        { return author; }
    public String getGenre()         { return genre; }
    public String getIsbn()          { return isbn; }
    public int    getTotalCopies()   { return totalCopies; }
    public int    getAvailableCopies() { return availableCopies; }
    public String getPublisher()     { return publisher; }
    public int    getYear()          { return year; }

    public boolean isAvailable()     { return availableCopies > 0; }

    public void decrementCopies()    { if (availableCopies > 0) availableCopies--; }
    public void incrementCopies()    { if (availableCopies < totalCopies) availableCopies++; }

    // For saving to CSV - escape commas
    public String toCSV() {
        return String.join(",",
            id, escape(title), escape(author), escape(genre),
            escape(isbn), String.valueOf(totalCopies),
            String.valueOf(availableCopies), escape(publisher), String.valueOf(year));
    }

    public static Book fromCSV(String line) {
        String[] p = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)", -1);
        return new Book(p[0], unescape(p[1]), unescape(p[2]), unescape(p[3]),
            unescape(p[4]), Integer.parseInt(p[5]), Integer.parseInt(p[6]),
            unescape(p[7]), Integer.parseInt(p[8]));
    }

    private static String escape(String s) {
        if (s.contains(",") || s.contains("\"")) return "\"" + s.replace("\"", "\"\"") + "\"";
        return s;
    }

    private static String unescape(String s) {
        if (s.startsWith("\"") && s.endsWith("\"")) {
            s = s.substring(1, s.length() - 1).replace("\"\"", "\"");
        }
        return s;
    }
}
