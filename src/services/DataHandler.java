package services;

import models.*;
import java.sql.*;


public class DataHandler {
    private static final String URL = "jdbc:mysql://mysql-db:3306/library_db?allowPublicKeyRetrieval=true&useSSL=false";
    private static final String USER = "root";
    private static final String PASS = "aman123";

    public static LibraryData load() {
        LibraryData data = new LibraryData();
        try (Connection conn = DriverManager.getConnection(URL, USER, PASS)) {
            System.out.println("🔌 Connected to MySQL Database.");
            initTables(conn);

            // Load Books
            try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery("SELECT * FROM books")) {
                while (rs.next()) {
                    Book b = new Book(rs.getString("title"), rs.getString("author"), rs.getString("field"), rs.getInt("total_qty"));
                    // Simple logic: if borrow count > 0, decrease availability
                    int borrowed = rs.getInt("borrowed_count");
                    for(int i=0; i<borrowed; i++) b.borrowCopy();
                    data.books.put(b.getTitle(), b);
                }
            }

            // Load Students
            try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery("SELECT * FROM students")) {
                while (rs.next()) {
                    Student s = new Student(rs.getString("name"), rs.getString("roll_no"));
                    String borrowed = rs.getString("borrowed_books");
                    if (borrowed != null && !borrowed.isEmpty()) {
                        for (String title : borrowed.split(",")) s.borrowBook(title);
                    }
                    data.students.put(s.id, s); // Ensure 'id' is accessible in User class
                }
            }
            
            // Load Admins (Create default if empty)
            try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery("SELECT * FROM admins")) {
                while (rs.next()) {
                    data.admins.put(rs.getString("admin_id"), new Admin(rs.getString("name"), rs.getString("admin_id")));
                }
            }
            if (data.admins.isEmpty()) data.admins.put("admin", new Admin("Super Admin", "admin"));

        } catch (SQLException e) {
            System.out.println("⚠️ DB Connection failed (Standard on 1st run if DB is initializing). Using RAM only.");
            data.admins.put("admin", new Admin("Super Admin", "admin"));
        }
        return data;
    }

    public static void save(LibraryData data) {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASS)) {
            conn.setAutoCommit(false);
            Statement clean = conn.createStatement();
            clean.executeUpdate("DELETE FROM books"); clean.executeUpdate("DELETE FROM students"); clean.executeUpdate("DELETE FROM admins");

            try (PreparedStatement ps = conn.prepareStatement("INSERT INTO books VALUES (?, ?, ?, ?, ?)")) {
                for (Book b : data.books.values()) {
                    ps.setString(1, b.getTitle()); ps.setString(2, "Unknown"); ps.setString(3, "General");
                    ps.setInt(4, b.getAvailableQuantity()); // Simplified
                    ps.setInt(5, 0); 
                    ps.addBatch();
                }
                ps.executeBatch();
            }
            
            try (PreparedStatement ps = conn.prepareStatement("INSERT INTO students VALUES (?, ?, ?)")) {
                for (Student s : data.students.values()) {
                    ps.setString(1, s.id); ps.setString(2, s.name); 
                    ps.setString(3, String.join(",", s.getBorrowedBooks()));
                    ps.addBatch();
                }
                ps.executeBatch();
            }
            conn.commit();
            System.out.println("💾 Data saved to MySQL.");
        } catch (SQLException e) { System.out.println("⚠️ Save failed: " + e.getMessage()); }
    }

    private static void initTables(Connection conn) throws SQLException {
        Statement stmt = conn.createStatement();
        stmt.executeUpdate("CREATE TABLE IF NOT EXISTS books (title VARCHAR(255), author VARCHAR(255), field VARCHAR(100), total_qty INT, borrowed_count INT)");
        stmt.executeUpdate("CREATE TABLE IF NOT EXISTS students (roll_no VARCHAR(50), name VARCHAR(100), borrowed_books TEXT)");
        stmt.executeUpdate("CREATE TABLE IF NOT EXISTS admins (admin_id VARCHAR(50), name VARCHAR(100))");
    }
}