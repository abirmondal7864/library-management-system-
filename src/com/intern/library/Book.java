package com.intern.library;

public class Book {
    private int id;
    private String title;
    private String author;
    private int year;
    private int totalCopies;
    private int availableCopies;

    public Book(int id, String title, String author, int year, int totalCopies, int availableCopies) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.year = year;
        this.totalCopies = totalCopies;
        this.availableCopies = availableCopies;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public int getYear() { return year; }
    public int getTotalCopies() { return totalCopies; }
    public int getAvailableCopies() { return availableCopies; }

    public void setAvailableCopies(int availableCopies) { this.availableCopies = availableCopies; }

    @Override
    public String toString() {
        return String.format("%d | %s | %s | %d | total:%d | avail:%d",
                id, title, author, year, totalCopies, availableCopies);
    }

    public String toCSV() {
        return String.format("%d,%s,%s,%d,%d,%d",
                id, escapeCSV(title), escapeCSV(author), year, totalCopies, availableCopies);
    }

    private String escapeCSV(String s) {
        if (s.contains(",") || s.contains("\"")) {
            s = s.replace("\"", "\"\"");
            return "\"" + s + "\"";
        }
        return s;
    }
}
