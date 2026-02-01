package example.models;

import java.util.ArrayList;
import java.util.List;

public class Book {
    private String title, author, category;

    public Book(String title, String author, String category) {
        this.title = title;
        this.author = author;
        this.category = category;
    }

    // Getter agar bisa dipanggil di Controller
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getCategory() { return category; }

    // Data Dummy untuk testing
    public static List<Book> getAllBooks() {
        List<Book> list = new ArrayList<>();
        list.add(new Book("Bumi Manusia", "Pramoedya Ananta Toer", "Novel"));
        list.add(new Book("Laskar Pelangi", "Andrea Hirata", "Inspirasi"));
        list.add(new Book("Negeri 5 Menara", "A. Fuadi", "Religi"));
        return list;
    }
}