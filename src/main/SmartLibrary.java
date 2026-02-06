package main;

import models.*;
import services.DataHandler;
import exceptions.LibraryExceptions.*; 
import java.util.Scanner;

public class SmartLibrary {
    private static LibraryData data;
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        // Load data at startup
        data = DataHandler.load();

        while (true) {
            System.out.println("\n=== SMART LIBRARY MANAGEMENT SYSTEM ===");
            System.out.println("1. Student Portal");
            System.out.println("2. Admin Portal");
            System.out.println("3. Exit & Save");
            System.out.print("Select Role: ");

            int choice = safeIntInput();

            switch (choice) {
                case 1: studentAuth(); break;
                case 2: adminAuth(); break;
                case 3: 
                    DataHandler.save(data);
                    System.out.println("Data saved. Goodbye!");
                    return;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    // --- AUTHENTICATION ---

    private static void studentAuth() {
        System.out.println("\n--- STUDENT PORTAL ---");
        System.out.println("1. Login");
        System.out.println("2. Register");
        int choice = safeIntInput();

        if (choice == 1) {
            System.out.print("Enter Roll Number: ");
            String roll = scanner.nextLine();
            if (data.students.containsKey(roll)) {
                studentMenu(data.students.get(roll));
            } else {
                System.out.println("❌ Student not found.");
            }
        } else if (choice == 2) {
            System.out.print("Enter Name: ");
            String name = scanner.nextLine();
            System.out.print("Enter Roll Number: ");
            String roll = scanner.nextLine();
            if (data.students.containsKey(roll)) {
                System.out.println("❌ Roll number already registered.");
            } else {
                data.students.put(roll, new Student(name, roll));
                System.out.println("✅ Registration successful! Please login.");
                DataHandler.save(data); // Auto-save on register
            }
        }
    }

    private static void adminAuth() {
        System.out.println("\n--- ADMIN PORTAL ---");
        System.out.println("1. Login");
        System.out.println("2. Register");
        int choice = safeIntInput();

        if (choice == 1) {
            System.out.print("Enter Admin ID: ");
            String id = scanner.nextLine();
            if (data.admins.containsKey(id)) {
                adminMenu(data.admins.get(id));
            } else {
                System.out.println("❌ Admin not found.");
            }
        } else if (choice == 2) {
            System.out.print("Enter Name: ");
            String name = scanner.nextLine();
            System.out.print("Enter Admin ID: ");
            String id = scanner.nextLine();
            if (data.admins.containsKey(id)) {
                System.out.println("❌ Admin ID already exists.");
            } else {
                data.admins.put(id, new Admin(name, id));
                System.out.println("✅ Admin registered!");
                DataHandler.save(data);
            }
        }
    }

    // --- MENUS ---

    private static void studentMenu(Student student) {
        while (true) {
            System.out.println("\n--- STUDENT MENU (" + student.getName() + ") ---");
            System.out.println("1. View All Books");
            System.out.println("2. Borrow Book");
            System.out.println("3. Return Book");
            System.out.println("4. View My Books");
            System.out.println("5. Logout");
            System.out.print("Choose: ");

            int choice = safeIntInput();
            if (choice == 5) break;

            try {
                switch(choice) {
                    case 1: viewAllBooks(); break;
                    case 2: borrowBook(student); break;
                    case 3: returnBook(student); break;
                    case 4: viewMyBooks(student); break;
                }
            } catch (LibraryException e) {
                System.out.println("⚠️ Error: " + e.getMessage());
            }
        }
    }

    private static void adminMenu(Admin admin) {
        while (true) {
            System.out.println("\n--- ADMIN MENU (" + admin.getName() + ") ---");
            System.out.println("1. Add/Update Book Stock");
            System.out.println("2. View All Books");
            System.out.println("3. Logout");
            System.out.print("Choose: ");
            
            int choice = safeIntInput();
            if (choice == 3) break;

            if (choice == 1) addBookStock();
            else if (choice == 2) viewAllBooks();
        }
    }

    // --- LOGIC ---

    private static void borrowBook(Student s) throws LibraryException {
        if (s.getBorrowedBooks().size() >= 3) throw new MaxBooksAllowedException();

        System.out.print("Enter Book Title to Borrow: ");
        String title = scanner.nextLine();

        if (!data.books.containsKey(title)) throw new LibraryException("Book not found.");
        
        Book b = data.books.get(title);

        if (b.getAvailableQuantity() <= 0) throw new BookNotAvailableException();
        if (s.hasBook(title)) throw new AlreadyBorrowedException();

        b.borrowCopy();
        s.borrowBook(title);
        System.out.println("✅ You have successfully borrowed: " + title);
        DataHandler.save(data);
    }

    private static void returnBook(Student s) throws LibraryException {
        if (s.getBorrowedBooks().isEmpty()) throw new LibraryException("You have no books to return.");

        System.out.println("Your borrowed books: " + s.getBorrowedBooks());
        System.out.print("Enter exact title to return: ");
        String title = scanner.nextLine();

        if (!s.hasBook(title)) throw new LibraryException("You don't have this book.");

        Book b = data.books.get(title);
        b.returnCopy();
        s.returnBook(title);
        System.out.println("✅ Returned successfully.");
        DataHandler.save(data);
    }

    private static void addBookStock() {
        System.out.print("Enter Book Title: ");
        String title = scanner.nextLine();
        
        if (data.books.containsKey(title)) {
            System.out.println("Book exists. Adding copies.");
            System.out.print("How many extra copies? ");
            int extra = safeIntInput();
            data.books.get(title).addStock(extra);
            System.out.println("✅ Stock updated.");
        } else {
            System.out.print("Enter Author: ");
            String author = scanner.nextLine();
            System.out.print("Enter Field of Study: ");
            String field = scanner.nextLine();
            System.out.print("Enter Initial Quantity: ");
            int qty = safeIntInput();
            data.books.put(title, new Book(title, author, field, qty));
            System.out.println("✅ New book added to library.");
        }
        DataHandler.save(data);
    }

    private static void viewAllBooks() {
        if (data.books.isEmpty()) {
            System.out.println("Library is empty.");
        } else {
            System.out.println("\n--- LIBRARY CATALOG ---");
            for (Book b : data.books.values()) {
                System.out.println(b);
            }
        }
    }

    private static void viewMyBooks(Student s) {
        if (s.getBorrowedBooks().isEmpty()) {
            System.out.println("No books borrowed.");
        } else {
            System.out.println("--- Borrowed Books ---");
            for (String title : s.getBorrowedBooks()) {
                System.out.println("- " + title);
            }
        }
    }

    private static int safeIntInput() {
        try {
            return Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}