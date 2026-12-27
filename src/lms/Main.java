package lms;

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

        Member student = new Student("M001", "Nadeesha Perera");
        Member staff = new Staff("M002", "Mr. Kasun Silva");
        library.addMember(student);
        library.addMember(staff);

        library.printAllLateFees(3);

        System.out.println("--- Loans ---");
        library.loanItem(b1, student);
        library.loanItem(b1, staff);
        library.loanItem(d1, staff);
        library.loanItem(m1, staff);

        System.out.println("--- Reservations ---");
        library.reserveIfPossible(b1, staff);
        library.reserveIfPossible(d1, staff);

        library.printMembersRankedByActivity();
    }
}