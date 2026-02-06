package models;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

// Container class for saving all data at once
public class LibraryData implements Serializable {
    private static final long serialVersionUID = 1L;
    public Map<String, Student> students = new HashMap<>();
    public Map<String, Admin> admins = new HashMap<>();
    public Map<String, Book> books = new HashMap<>();
}