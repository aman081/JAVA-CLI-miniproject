package exceptions;

public class LibraryExceptions {
    
    // Base Exception
    public static class LibraryException extends Exception {
        public LibraryException(String message) { super(message); }
    }

    // Specific Exceptions
    public static class MaxBooksAllowedException extends LibraryException {
        public MaxBooksAllowedException() { super("You have reached the maximum borrowing limit (3 books)."); }
    }

    public static class BookNotAvailableException extends LibraryException {
        public BookNotAvailableException() { super("This book is currently out of stock."); }
    }

    public static class AlreadyBorrowedException extends LibraryException {
        public AlreadyBorrowedException() { super("You already have a copy of this book."); }
    }
}