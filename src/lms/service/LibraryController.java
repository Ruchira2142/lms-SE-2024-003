package lms.service;

import lms.Exception.ItemNotAvailableException;
import lms.model.*;

import java.util.List;
import java.util.Map;

public class LibraryController {
    private final Library library;

    public LibraryController(Library library) {
        this.library = library;
    }

    public void addItem(String type, String id, String title, String detail) {
        if (library.hasItem(id)) {
            throw new IllegalArgumentException("An item with id '" + id + "' already exists");
        }
        switch (type) {
            case "Book" -> library.addItem(new Book(id, title, detail));
            case "DVD" -> library.addItem(new DVD(id, title, parseWholeNumber(detail, "Duration")));
            case "Magazine" -> library.addItem(new Magazine(id, title, parseWholeNumber(detail, "Issue number")));
            default -> throw new IllegalArgumentException("Unknown item type: " + type);
        }
    }

    public void borrow(String itemId, String memberId) throws ItemNotAvailableException {
        library.borrowItem(itemId, memberId);
    }

    public void giveBack(String itemId) throws ItemNotAvailableException {
        library.returnItem(itemId);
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

    private int parseWholeNumber(String text, String label) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(label + " must be a whole number");
        }
    }
}