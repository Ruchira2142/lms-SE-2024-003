package lms.service;

import lms.Exception.ItemNotAvailableException;
import lms.Exception.MemberNotFoundException;
import lms.dao.ItemDAO;
import lms.dao.LoanDAO;
import lms.dao.MemberDAO;
import lms.model.Book;
import lms.model.DVD;
import lms.model.LibraryItem;
import lms.model.Magazine;
import lms.model.Member;

import java.util.List;
import java.util.Map;

public class LibraryController {
    private final Library library;
    private final ItemDAO itemDAO;
    private final MemberDAO memberDAO;
    private final LoanDAO loanDAO;

    public LibraryController(Library library, ItemDAO itemDAO, MemberDAO memberDAO, LoanDAO loanDAO) {
        this.library = library;
        this.itemDAO = itemDAO;
        this.memberDAO = memberDAO;
        this.loanDAO = loanDAO;
    }

    public synchronized void addItem(String type, String id, String title, String detail) {
        if (library.hasItem(id)) {
            throw new IllegalArgumentException("An item with id '" + id + "' already exists");
        }
        LibraryItem item = switch (type) {
            case "Book" -> new Book(id, title, detail);
            case "DVD" -> new DVD(id, title, parseWholeNumber(detail, "Duration"));
            case "Magazine" -> new Magazine(id, title, parseWholeNumber(detail, "Issue number"));
            default -> throw new IllegalArgumentException("Unknown item type: " + type);
        };
        itemDAO.insert(item);
        library.addItem(item);
    }

    public synchronized void addMember(Member member) {
        memberDAO.insert(member);
        library.addMember(member);
    }

    public synchronized void borrow(String itemId, String memberId) throws ItemNotAvailableException, MemberNotFoundException {
        Member member = library.findMember(memberId);
        LibraryItem item = library.findItem(itemId);
        if (item.isBorrowed()) {
            throw new ItemNotAvailableException(item.getTitle() + " is already on loan.");
        }
        loanDAO.insertLoan(itemId, memberId);
        try {
            item.loan(member);
        } catch (RuntimeException | ItemNotAvailableException e) {
            loanDAO.markReturned(itemId);
            throw e;
        }
    }

    public synchronized void giveBack(String itemId) throws ItemNotAvailableException {
        LibraryItem item = library.findItem(itemId);
        if (!item.isBorrowed()) {
            throw new ItemNotAvailableException(item.getTitle() + " is not on loan.");
        }
        loanDAO.markReturned(itemId);
        item.returnItem();
    }

    public int countOverdue() {
        int loanDays = Integer.getInteger("lms.loan.days", 14);
        List<LoanDAO.OpenLoan> openLoans = loanDAO.findAllOpenLoans();
        if (loanDays <= 0) {
            return openLoans.size();
        }
        int overdue = 0;
        long cutoffMillis = loanDays * 24L * 60L * 60L * 1000L;
        long now = System.currentTimeMillis();
        for (LoanDAO.OpenLoan loan : openLoans) {
            if (now - parseBorrowedAtMillis(loan.borrowedAt()) >= cutoffMillis) {
                overdue++;
            }
        }
        return overdue;
    }

    public List<LibraryItem> getItems() {
        return library.getItems();
    }

    public List<Member> getMembers() {
        return library.getMembers();
    }

    public List<LibraryItem> search(String query) {
        if (query == null || query.isBlank()) {
            return library.getItems();
        }
        return library.search(query);
    }

    public String loanReport() {
        Map<String, Long> counts = library.loansPerMember();
        long available = library.availableItems().size();
        StringBuilder sb = new StringBuilder("Items currently on loan:\n");
        if (counts.isEmpty()) {
            sb.append("  None\n");
        } else {
            counts.forEach((name, count) -> sb.append("  ").append(name).append(": ").append(count).append("\n"));
        }
        sb.append("\nAvailable: ").append(available);
        return sb.toString();
    }

    public List<LoanDAO.LoanHistoryRow> loanHistory() {
        return loanDAO.findHistory();
    }

    private long parseBorrowedAtMillis(String borrowedAt) {
        if (borrowedAt == null || borrowedAt.isBlank()) {
            return 0L;
        }
        try {
            java.time.LocalDateTime dt = java.time.LocalDateTime.parse(
                    borrowedAt.trim().replace(" ", "T"),
                    java.time.format.DateTimeFormatter.ISO_LOCAL_DATE_TIME
            );
            return dt.atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli();
        } catch (Exception e) {
            return 0L;
        }
    }

    private int parseWholeNumber(String text, String label) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(label + " must be a whole number");
        }
    }
}