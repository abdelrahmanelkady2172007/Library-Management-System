import java.time.LocalDate;

public class BorrowRecord {
    private String txId, bookId, userId;
    private LocalDate borrowDate, dueDate, returnDate;
    private boolean returned;

    public BorrowRecord(String txId, String bookId, String userId, LocalDate borrowDate) {
        this.txId = txId;
        this.bookId = bookId;
        this.userId = userId;
        this.borrowDate = borrowDate;
        this.dueDate = borrowDate.plusDays(14); // 2 weeks loan period
        this.returned = false;
        this.returnDate = null;
    }

    // Used when loading from file
    public BorrowRecord(String txId, String bookId, String userId,
                        LocalDate borrowDate, LocalDate dueDate,
                        LocalDate returnDate, boolean returned) {
        this.txId = txId;
        this.bookId = bookId;
        this.userId = userId;
        this.borrowDate = borrowDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
        this.returned = returned;
    }

    public String    getTxId()       { return txId; }
    public String    getBookId()     { return bookId; }
    public String    getUserId()     { return userId; }
    public LocalDate getBorrowDate() { return borrowDate; }
    public LocalDate getDueDate()    { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public boolean   isReturned()    { return returned; }

    public boolean isOverdue() {
        return !returned && LocalDate.now().isAfter(dueDate);
    }

    public void markReturned() {
        this.returned = true;
        this.returnDate = LocalDate.now();
    }

    public String toCSV() {
        return String.join(",",
            txId, bookId, userId,
            borrowDate.toString(),
            dueDate.toString(),
            returnDate != null ? returnDate.toString() : "null",
            String.valueOf(returned));
    }

    public static BorrowRecord fromCSV(String line) {
        String[] p = line.split(",", 7);
        LocalDate returnDate = p[5].equals("null") ? null : LocalDate.parse(p[5]);
        return new BorrowRecord(p[0], p[1], p[2],
            LocalDate.parse(p[3]), LocalDate.parse(p[4]),
            returnDate, Boolean.parseBoolean(p[6]));
    }
}
