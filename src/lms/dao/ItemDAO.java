package lms.dao;

import lms.Exception.DataAccessException;
import lms.model.Book;
import lms.model.DVD;
import lms.model.LibraryItem;
import lms.model.Magazine;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ItemDAO {
    public void insert(LibraryItem item) {
        String sql = "INSERT INTO items (id, type, title, detail) VALUES (?, ?, ?, ?)";
        String type = typeOf(item);
        String detail = detailOf(item);
        try (Connection con = Database.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, item.getId());
            ps.setString(2, type);
            ps.setString(3, item.getTitle());
            ps.setString(4, detail);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Failed to insert item " + item.getId(), e);
        }
    }

    public Optional<LibraryItem> findById(String id) {
        String sql = "SELECT id, type, title, detail FROM items WHERE id = ?";
        try (Connection con = Database.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to find item " + id, e);
        }
    }

    public List<LibraryItem> findAll() {
        String sql = "SELECT id, type, title, detail FROM items ORDER BY id";
        List<LibraryItem> result = new ArrayList<>();
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
            return result;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to load items", e);
        }
    }

    public boolean exists(String id) {
        return findById(id).isPresent();
    }

    private LibraryItem mapRow(ResultSet rs) throws SQLException {
        String id = rs.getString("id");
        String type = rs.getString("type");
        String title = rs.getString("title");
        String detail = rs.getString("detail");
        return switch (type) {
            case "Book" -> new Book(id, title, detail);
            case "DVD" -> new DVD(id, title, Integer.parseInt(detail));
            case "Magazine" -> new Magazine(id, title, Integer.parseInt(detail));
            default -> throw new DataAccessException("Unknown item type in DB: " + type, null);
        };
    }

    private String typeOf(LibraryItem item) {
        if (item instanceof Book) return "Book";
        if (item instanceof DVD) return "DVD";
        if (item instanceof Magazine) return "Magazine";
        throw new IllegalArgumentException("Unsupported item type: " + item.getClass().getName());
    }

    private String detailOf(LibraryItem item) {
        if (item instanceof Book b) return b.getAuthor();
        if (item instanceof DVD d) return String.valueOf(d.getDurationMinutes());
        if (item instanceof Magazine m) return String.valueOf(m.getIssueNumber());
        return "";
    }
}