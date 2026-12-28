package lms.dao;

import lms.Exception.DataAccessException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class LoanDAO {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public record OpenLoan(String itemId, String memberId, String borrowedAt) {
    }

    public record LoanHistoryRow(String borrowedAt, String itemTitle, String memberName, String returnedAt) {
    }

    public void insertLoan(String itemId, String memberId) {
        String sql = "INSERT INTO loans (item_id, member_id, borrowed_at, returned_at) VALUES (?, ?, ?, NULL)";
        String now = LocalDateTime.now().format(FMT);
        try (Connection con = Database.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, itemId);
            ps.setString(2, memberId);
            ps.setString(3, now);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not record the loan of " + itemId, e);
        }
    }

    public void markReturned(String itemId) {
        String sql = "UPDATE loans SET returned_at = ? WHERE item_id = ? AND returned_at IS NULL";
        String now = LocalDateTime.now().format(FMT);
        try (Connection con = Database.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, now);
            ps.setString(2, itemId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not mark loan returned for " + itemId, e);
        }
    }

    public Optional<OpenLoan> findOpenLoanByItem(String itemId) {
        String sql = "SELECT item_id, member_id, borrowed_at FROM loans WHERE item_id = ? AND returned_at IS NULL";
        try (Connection con = Database.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, itemId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(new OpenLoan(
                        rs.getString("item_id"),
                        rs.getString("member_id"),
                        rs.getString("borrowed_at")
                ));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to check open loan for " + itemId, e);
        }
    }

    public List<OpenLoan> findAllOpenLoans() {
        String sql = "SELECT item_id, member_id, borrowed_at FROM loans WHERE returned_at IS NULL ORDER BY borrowed_at";
        List<OpenLoan> result = new ArrayList<>();
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(new OpenLoan(
                        rs.getString("item_id"),
                        rs.getString("member_id"),
                        rs.getString("borrowed_at")
                ));
            }
            return result;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to load open loans", e);
        }
    }

    public List<LoanHistoryRow> findHistory() {
        String sql = "SELECT l.borrowed_at, i.title, m.name, l.returned_at "
                + "FROM loans l "
                + "JOIN items i ON l.item_id = i.id "
                + "JOIN members m ON l.member_id = m.id "
                + "ORDER BY l.borrowed_at DESC";
        List<LoanHistoryRow> result = new ArrayList<>();
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(new LoanHistoryRow(
                        rs.getString("borrowed_at"),
                        rs.getString("title"),
                        rs.getString("name"),
                        rs.getString("returned_at")
                ));
            }
            return result;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to load loan history", e);
        }
    }
}