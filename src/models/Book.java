package models;

import java.io.Serializable;

public class Book implements Serializable {
    private static final long serialVersionUID = 1L;
    private String title;
    private String author;
    private String fieldOfStudy;
    private int totalQuantity;
    private int availableQuantity;

    public Book(String title, String author, String fieldOfStudy, int quantity) {
        this.title = title;
        this.author = author;
        this.fieldOfStudy = fieldOfStudy;
        this.totalQuantity = quantity;
        this.availableQuantity = quantity;
    }

    // Getters and Setters needed for logic access
    public String getTitle() { return title; }
    public int getAvailableQuantity() { return availableQuantity; }
    
    public void borrowCopy() {
        if (availableQuantity > 0) availableQuantity--;
    }
    
    public void returnCopy() {
        if (availableQuantity < totalQuantity) availableQuantity++;
    }
    
    public void addStock(int amount) {
        this.totalQuantity += amount;
        this.availableQuantity += amount;
    }

    @Override
    public String toString() {
        return String.format("%-25s | Author: %-15s | Field: %-10s | Available: %d/%d", 
            title, author, fieldOfStudy, availableQuantity, totalQuantity);
    }
}