package lms.service;

import lms.Exception.ItemNotAvailableException;
import lms.Exception.MemberNotFoundException;
import lms.model.LibraryItem;
import lms.model.Member;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class Library {
    private final List<LibraryItem> items = new ArrayList<>();
    private final List<Member> members = new ArrayList<>();

    public synchronized void addItem(LibraryItem item) {
        items.add(item);
    }

    public synchronized void addMember(Member member) {
        members.add(member);
    }

    public synchronized boolean hasItem(String id) {
        return items.stream().anyMatch(i -> i.getId().equals(id));
    }

    public synchronized LibraryItem findItem(String id) {
        return items.stream()
                .filter(i -> i.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Item not found: " + id));
    }

    public synchronized Member findMember(String id) throws MemberNotFoundException {
        return members.stream()
                .filter(m -> m.getName().equals(id))
                .findFirst()
                .orElseThrow(() -> new MemberNotFoundException("Member not found: " + id));
    }

    public synchronized List<LibraryItem> getItems() {
        return new ArrayList<>(items);
    }

    public synchronized List<Member> getMembers() {
        return new ArrayList<>(members);
    }

    public synchronized List<LibraryItem> search(String query) {
        String q = query.toLowerCase();
        return items.stream()
                .filter(i -> i.getId().toLowerCase().contains(q) || i.getTitle().toLowerCase().contains(q))
                .collect(Collectors.toList());
    }

    public synchronized List<LibraryItem> availableItems() {
        return items.stream().filter(i -> !i.isBorrowed()).collect(Collectors.toList());
    }

    public synchronized Map<String, Long> loansPerMember() {
        Map<String, Long> counts = new LinkedHashMap<>();
        for (LibraryItem item : items) {
            if (item.isBorrowed() && item.getBorrowedBy() != null) {
                String name = item.getBorrowedBy().getName();
                counts.put(name, counts.getOrDefault(name, 0L) + 1);
            }
        }
        return counts;
    }

    public synchronized void borrowItem(String itemId, String memberId)
            throws ItemNotAvailableException, MemberNotFoundException {
        Member member = findMember(memberId);
        LibraryItem item = findItem(itemId);
        if (item.isBorrowed()) {
            throw new ItemNotAvailableException(item.getTitle() + " is already on loan.");
        }
        item.loan(member);
    }

    public synchronized void returnItem(String itemId) throws ItemNotAvailableException {
        LibraryItem item = findItem(itemId);
        if (!item.isBorrowed()) {
            throw new ItemNotAvailableException(item.getTitle() + " is not on loan.");
        }
        item.returnItem();
    }
}