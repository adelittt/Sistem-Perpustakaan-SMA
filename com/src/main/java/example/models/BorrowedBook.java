package example.models;

import java.time.LocalDate;

public class BorrowedBook {
    private int bookId;
    private String title, cover, nis;
    private LocalDate borrowDate, dueDate;
    private boolean returned;

    public BorrowedBook(int bookId, String title, String cover, String nis, LocalDate borrowDate, LocalDate dueDate) {
        this.bookId = bookId; 
        this.title = title; 
        this.cover = cover; 
        this.nis = nis;
        this.borrowDate = borrowDate; 
        this.dueDate = dueDate; 
        this.returned = false;
    }

    // Getter untuk data peminjaman
    public int getBookId() { return bookId; }
    public String getTitle() { return title; }
    public String getCover() { return cover; }
    public String getNis() { return nis; }
    public LocalDate getBorrowDate() { return borrowDate; }
    public LocalDate getDueDate() { return dueDate; }
    public boolean isReturned() { return returned; }
    
    // Setter untuk status pengembalian
    public void setReturned(boolean returned) { this.returned = returned; }
}