package lms;

import lms.dao.Database;
import lms.dao.ItemDAO;
import lms.dao.LoanDAO;
import lms.dao.MemberDAO;
import lms.Exception.DataAccessException;
import lms.model.Book;
import lms.model.DVD;
import lms.model.Staff;
import lms.model.Student;

public class DaoDemo {
    public static void main(String[] args) {
        Database.init();
        ItemDAO itemDAO = new ItemDAO();
        MemberDAO memberDAO = new MemberDAO();
        LoanDAO loanDAO = new LoanDAO();

        if (!itemDAO.exists("B100")) {
            itemDAO.insert(new Book("B100", "Head First Java", "Kathy Sierra"));
        }
        if (itemDAO.findById("D100").isEmpty()) {
            itemDAO.insert(new DVD("D100", "Databases 101", 90));
        }
        if (memberDAO.findById("M100").isEmpty()) {
            memberDAO.insert(new Student("M100", "Amal Fernando"));
        }
        if (memberDAO.findById("M101").isEmpty()) {
            memberDAO.insert(new Staff("M101", "Ms. Priya"));
        }

        System.out.println("--- items in the database ---");
        itemDAO.findAll().forEach(System.out::println);

        System.out.println("--- members in the database ---");
        memberDAO.findAll().forEach(System.out::println);

        if (loanDAO.findOpenLoanByItem("B100").isEmpty()) {
            loanDAO.insertLoan("B100", "M100");
        }

        System.out.println("--- open loans ---");
        loanDAO.findAllOpenLoans().forEach(System.out::println);

        System.out.println("--- history (JOIN) ---");
        loanDAO.findHistory().forEach(r -> System.out.println(
                r.borrowedAt() + " | " + r.itemTitle() + " | " + r.memberName() + " | " + r.returnedAt()
        ));

        System.out.println("--- foreign key check: loan for a member that does not exist ---");
        try {
            loanDAO.insertLoan("B100", "M999");
        } catch (DataAccessException e) {
            System.out.println("Rejected: " + e.getMessage());
        }
    }
}