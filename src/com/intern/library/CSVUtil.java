package com.intern.library;

import java.io.*;
import java.util.*;

public class CSVUtil {

    // Read books from CSV file
    public static List<Book> readBooks(String filePath) {
        List<Book> books = new ArrayList<>();
        File f = new File(filePath);
        if (!f.exists()) return books;

        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                // split by comma but handle quoted commas
                List<String> cols = parseCSVLine(line);
                if (cols.size() < 6) continue;
                int id = Integer.parseInt(cols.get(0));
                String title = cols.get(1);
                String author = cols.get(2);
                int year = Integer.parseInt(cols.get(3));
                int total = Integer.parseInt(cols.get(4));
                int avail = Integer.parseInt(cols.get(5));
                books.add(new Book(id, title, author, year, total, avail));
            }
        } catch (IOException e) {
            System.err.println("Error reading books file: " + e.getMessage());
        }

        return books;
    }

    // Write books to CSV (overwrite)
    public static void writeBooks(String filePath, List<Book> books) {
        File dir = new File(filePath).getParentFile();
        if (dir != null) dir.mkdirs();
        try (PrintWriter pw = new PrintWriter(new FileWriter(filePath))) {
            for (Book b : books) {
                pw.println(b.toCSV());
            }
        } catch (IOException e) {
            System.err.println("Error writing books file: " + e.getMessage());
        }
    }

    // Issued CSV is simple; we'll store: issueId,bookId,borrowerName,issueDate
    public static void appendIssued(String filePath, String line) {
        try {
            File dir = new File(filePath).getParentFile();
            if (dir != null) dir.mkdirs();
            try (PrintWriter pw = new PrintWriter(new FileWriter(filePath, true))) {
                pw.println(line);
            }
        } catch (IOException e) {
            System.err.println("Error writing issued file: " + e.getMessage());
        }
    }

    public static List<String> readAllLines(String filePath) {
        List<String> out = new ArrayList<>();
        File f = new File(filePath);
        if (!f.exists()) return out;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                out.add(line);
            }
        } catch (IOException e) {
            System.err.println("Error reading file: " + e.getMessage());
        }
        return out;
    }

    // basic CSV parser supporting quoted fields
    public static List<String> parseCSVLine(String line) {
        List<String> cols = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (inQuotes) {
                if (c == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') { // escaped quote
                        cur.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    cur.append(c);
                }
            } else {
                if (c == '"') {
                    inQuotes = true;
                } else if (c == ',') {
                    cols.add(cur.toString());
                    cur.setLength(0);
                } else {
                    cur.append(c);
                }
            }
        }
        cols.add(cur.toString());
        return cols;
    }
}
