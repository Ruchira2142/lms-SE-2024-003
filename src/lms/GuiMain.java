package lms;

import lms.dao.Database;
import lms.dao.ItemDAO;
import lms.dao.LoanDAO;
import lms.dao.MemberDAO;
import lms.model.Book;
import lms.model.DVD;
import lms.model.LibraryItem;
import lms.model.Magazine;
import lms.model.Member;
import lms.model.Staff;
import lms.model.Student;
import lms.service.Library;
import lms.service.LibraryController;
import lms.ui.MainFrame;

import javax.swing.SwingUtilities;

public class GuiMain {
    public static void main(String[] args) {
        Database.init();

        ItemDAO itemDAO = new ItemDAO();
        MemberDAO memberDAO = new MemberDAO();
        LoanDAO loanDAO = new LoanDAO();

        if (itemDAO.findAll().isEmpty()) {
            itemDAO.insert(new Book("B001", "Clean Code", "Robert C. Martin"));
            itemDAO.insert(new Book("B002", "Refactoring", "Martin Fowler"));
            itemDAO.insert(new DVD("D001", "Introduction to Algorithms", 120));
            itemDAO.insert(new Magazine("G001", "Software Weekly", 42));
        }

        if (memberDAO.findAll().isEmpty()) {
            memberDAO.insert(new Student("M001", "Nadeesha Perera"));
            memberDAO.insert(new Staff("M002", "Mr. Kasun Silva"));
        }

        Library library = new Library();
        for (LibraryItem item : itemDAO.findAll()) {
            library.addItem(item);
        }
        for (Member member : memberDAO.findAll()) {
            library.addMember(member);
        }
        for (LoanDAO.OpenLoan open : loanDAO.findAllOpenLoans()) {
            try {
                library.borrowItem(open.itemId(), open.memberId());
            } catch (Exception ignored) {
            }
        }

        LibraryController controller = new LibraryController(library, itemDAO, memberDAO, loanDAO);
        SwingUtilities.invokeLater(() -> new MainFrame(controller).setVisible(true));
    }
}