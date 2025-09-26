package com.intern.library;

import java.util.List;
import java.util.Scanner;

public class Main {
    private static final String BOOKS_CSV = "C:\\Users\\abirm\\Desktop\\Java\\Intellij Projects\\LibraryManagement\\data\\books.csv";
    private static final String ISSUED_CSV = "C:\\Users\\abirm\\Desktop\\Java\\Intellij Projects\\LibraryManagement\\data\\issued.csv";

    public static void main(String[] args) {
        Library lib = new Library(BOOKS_CSV, ISSUED_CSV);
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n=== Library Management ===");
            System.out.println("1. List all books");
            System.out.println("2. Search by title");
            System.out.println("3. Add book");
            System.out.println("4. Remove book");
            System.out.println("5. Issue book");
            System.out.println("6. Return book");
            System.out.println("7. Exit");
            System.out.print("Choose: ");
            String c = sc.nextLine().trim();

            switch (c) {
                case "1":
                    List<Book> all = lib.listAll();
                    System.out.println("Books:");
                    for (Book b : all) System.out.println(b);
                    break;
                case "2":
                    System.out.print("Enter title query: ");
                    String q = sc.nextLine().trim();
                    List<Book> res = lib.searchByTitle(q);
                    if (res.isEmpty()) System.out.println("No results.");
                    else res.forEach(System.out::println);
                    break;
                case "3":
                    System.out.print("Title: ");
                    String title = sc.nextLine().trim();
                    System.out.print("Author: ");
                    String author = sc.nextLine().trim();
                    System.out.print("Year: ");
                    int year = Integer.parseInt(sc.nextLine().trim());
                    System.out.print("Copies: ");
                    int copies = Integer.parseInt(sc.nextLine().trim());
                    Book b = lib.addBook(title, author, year, copies);
                    System.out.println("Added: " + b);
                    break;
                case "4":
                    System.out.print("Book ID to remove: ");
                    int id = Integer.parseInt(sc.nextLine().trim());
                    boolean ok = lib.removeBook(id);
                    System.out.println(ok ? "Removed." : "Not found.");
                    break;
                case "5":
                    System.out.print("Book ID to issue: ");
                    int idToIssue = Integer.parseInt(sc.nextLine().trim());
                    System.out.print("Borrower name: ");
                    String borrowerIssue = sc.nextLine().trim();
                    boolean issueOk = lib.issueBook(idToIssue, borrowerIssue);
                    System.out.println(issueOk ? "Issued successfully." : "Issue failed (no copies or invalid id).");
                    break;
                case "6":
                    System.out.print("Book ID to return: ");
                    int idToReturn = Integer.parseInt(sc.nextLine().trim());
                    System.out.print("Borrower name: ");
                    String borrowerReturn = sc.nextLine().trim();
                    boolean returnOk = lib.returnBook(idToReturn, borrowerReturn);
                    System.out.println(returnOk ? "Returned." : "Return failed (no matching issued record).");
                    break;
                case "7":
                    System.out.println("Saving and exiting...");
                    break;
                default:
                    System.out.println("Invalid option.");
                    break;
            }
        }
    }
}
