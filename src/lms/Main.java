package lms;

import lms.Exception.ItemNotAvailableException;
import lms.Exception.MemberNotFoundException;
import lms.model.*;
import lms.service.Library;

public class Main {
    public static void main(String[] args) {
        Library library = new Library();

        Book b1 = new Book("B001", "Clean Code", "Robert C. Martin");
        DVD d1 = new DVD("D001", "Introduction to Algorithms", 120);
        Magazine m1 = new Magazine("MG01", "Software Weekly", 42);

        library.addItem(b1);
        library.addItem(d1);
        library.addItem(m1);

        library.addMember(new Student("M001", "Nadeesha Perera"));
        library.addMember(new Staff("M002", "Mr. Kasun Silva"));

        attemptBorrow(library, "--- 1. Happy path ---", "B001", "M001");
        attemptBorrow(library, "--- 2. Already on loan (checked exception) ---", "B001", "M002");
        attemptBorrow(library, "--- 3. Unknown member (unchecked exception) ---", "D001", "M999");
        attemptBorrow(library, "--- 4. Unknown item ---", "X404", "M001");

        System.out.println("--- 5. Returning something not on loan ---");
        try {
            library.returnItem("D001");
        } catch (ItemNotAvailableException e) {
            System.out.println("Cannot return: " + e.getMessage());
        }

        System.out.println("--- 6. Bad data (IllegalArgumentException) ---");
        try {
            new Book("B009", " ", "Author");
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid book: " + e.getMessage());
        }

        System.out.println("--- 7. Student limit of 3 ---");
        library.addItem(new Book("B003", "Refactoring", "Martin Fowler"));
        library.addItem(new Book("B004", "Head First Java", "Kathy Sierra"));
        library.addItem(new Book("B005", "Effective Java", "Joshua Bloch"));
        library.addItem(new Magazine("G001", "Tech Monthly", 10));
        attemptBorrow(library, "", "D001", "M001");
        attemptBorrow(library, "", "G001", "M001");
        attemptBorrow(library, "", "B003", "M001");
        attemptBorrow(library, "", "B004", "M001");

        System.out.println("--- 8. Return frees a slot ---");
        try {
            library.returnItem("B001");
        } catch (ItemNotAvailableException e) {
            System.out.println("Cannot return: " + e.getMessage());
        }
        attemptBorrow(library, "", "B004", "M001");
    }

    private static void attemptBorrow(Library library, String header, String itemId, String memberId) {
        if (!header.isBlank()) {
            System.out.println(header);
        }
        try {
            library.borrowItem(itemId, memberId);
        } catch (MemberNotFoundException e) {
            System.out.println("Unknown member: " + e.getMemberId());
        } catch (ItemNotAvailableException e) {
            System.out.println("Cannot borrow: " + e.getMessage());
        } finally {
            System.out.println("(attempt finished: item " + itemId + ", member " + memberId + ")");
        }
    }
}