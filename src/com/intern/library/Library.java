package com.intern.library;

import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

public class Library {
    private List<Book> books;
    private String booksFile;
    private String issuedFile;
    private AtomicInteger nextIssueId;
    private AtomicInteger nextBookId;

    public Library(String booksFile, String issuedFile) {
        this.booksFile = booksFile;
        this.issuedFile = issuedFile;
        this.books = CSVUtil.readBooks(booksFile);
        this.nextIssueId = new AtomicInteger(determineNextIssueId());
        this.nextBookId = new AtomicInteger(determineNextBookId());
    }

    private int determineNextBookId() {
        int max = 0;
        for (Book b : books) max = Math.max(max, b.getId());
        return max + 1;
    }

    private int determineNextIssueId() {
        List<String> lines = CSVUtil.readAllLines(issuedFile);
        int max = 0;
        for (String l : lines) {
            if (l.trim().isEmpty() || l.startsWith("#")) continue;
            String[] parts = l.split(",", 2);
            try {
                int id = Integer.parseInt(parts[0]);
                max = Math.max(max, id);
            } catch (Exception ignored) {}
        }
        return max + 1;
    }

    public Book addBook(String title, String author, int year, int copies) {
        int id = nextBookId.getAndIncrement();
        Book b = new Book(id, title, author, year, copies, copies);
        books.add(b);
        CSVUtil.writeBooks(booksFile, books);
        return b;
    }

    public boolean removeBook(int bookId) {
        Optional<Book> opt = books.stream().filter(b -> b.getId() == bookId).findFirst();
        if (opt.isPresent()) {
            books.remove(opt.get());
            CSVUtil.writeBooks(booksFile, books);
            return true;
        }
        return false;
    }

    public List<Book> searchByTitle(String query) {
        String q = query.toLowerCase();
        List<Book> out = new ArrayList<>();
        for (Book b : books) {
            if (b.getTitle().toLowerCase().contains(q)) out.add(b);
        }
        return out;
    }

    public List<Book> listAll() { return new ArrayList<>(books); }

    public boolean issueBook(int bookId, String borrowerName) {
        for (Book b : books) {
            if (b.getId() == bookId) {
                if (b.getAvailableCopies() > 0) {
                    b.setAvailableCopies(b.getAvailableCopies() - 1);
                    int issueId = nextIssueId.getAndIncrement();
                    String line = String.format("%d,%d,%s,%s", issueId, bookId, escape(borrowerName), LocalDate.now().toString());
                    CSVUtil.appendIssued(issuedFile, line);
                    CSVUtil.writeBooks(booksFile, books);
                    return true;
                }
            }
        }
        return false;
    }

    public boolean returnBook(int bookId, String borrowerName) {
        // For simplicity: when returning, just increase availableCopies and remove issued entry if exists
        boolean found = false;
        List<String> lines = CSVUtil.readAllLines(issuedFile);
        List<String> newLines = new ArrayList<>();
        for (String l : lines) {
            if (l.trim().isEmpty() || l.startsWith("#")) {
                newLines.add(l);
                continue;
            }
            String[] parts = l.split(",",4);
            if (parts.length < 4) {
                newLines.add(l);
                continue;
            }
            try {
                int issueId = Integer.parseInt(parts[0]);
                int bId = Integer.parseInt(parts[1]);
                String borrower = parts[2];
                if (bId == bookId && borrower.equals(borrowerName) && !found) {
                    // skip (i.e., remove one matching issued record)
                    found = true;
                } else {
                    newLines.add(l);
                }
            } catch (Exception e) {
                newLines.add(l);
            }
        }
        if (found) {
            // rewrite issued file
            try (java.io.PrintWriter pw = new java.io.PrintWriter(new java.io.FileWriter(issuedFile))) {
                for (String l : newLines) pw.println(l);
            } catch (Exception e) {
                System.err.println("Error updating issued file: " + e.getMessage());
            }
            for (Book b : books) {
                if (b.getId() == bookId) {
                    b.setAvailableCopies(b.getAvailableCopies() + 1);
                    CSVUtil.writeBooks(booksFile, books);
                    return true;
                }
            }
        }
        return false;
    }

    private String escape(String s) {
        if (s.contains(",")) return "\"" + s.replace("\"","\"\"") + "\"";
        return s;
    }
}
