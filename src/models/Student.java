package models;

import java.util.ArrayList;
import java.util.List;

public class Student extends User {
    private List<String> borrowedBookTitles;

    public Student(String name, String rollNo) {
        super(name, rollNo);
        this.borrowedBookTitles = new ArrayList<>();
    }

    public List<String> getBorrowedBooks() {
        return borrowedBookTitles;
    }
    
    public void borrowBook(String title) {
        borrowedBookTitles.add(title);
    }
    
    public void returnBook(String title) {
        borrowedBookTitles.remove(title);
    }
    
    public boolean hasBook(String title) {
        return borrowedBookTitles.contains(title);
    }
}