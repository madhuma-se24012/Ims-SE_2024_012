package lms.dao;

import lms.exception.DataAccessException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class LoanDAO
{
    private static final DateTimeFormatter SQL_DATE_TIME =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public void recordLoan(String itemId, String memberId)
    {
        String sql =
                "INSERT INTO loans (item_id, member_id, borrowed_at) " +
                        "VALUES (?, ?, datetime('now','localtime'))";

        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql))
        {
            ps.setString(1, itemId);
            ps.setString(2, memberId);
            ps.executeUpdate();
        }
        catch (SQLException e)
        {
            throw new DataAccessException("Could not record the loan of " + itemId, e);
        }
    }

    public void recordReturn(String itemId)
    {
        String sql =
                "UPDATE loans SET returned_at = datetime('now','localtime') " +
                        "WHERE item_id = ? AND returned_at IS NULL";

        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql))
        {
            ps.setString(1, itemId);
            ps.executeUpdate();
        }
        catch (SQLException e)
        {
            throw new DataAccessException("Could not record return of " + itemId, e);
        }
    }

    public int countOverdue(int days)
    {
        String sql = "SELECT COUNT(*) FROM loans WHERE returned_at IS NULL AND borrowed_at < ?";
        String cutoff = LocalDateTime.now().minusDays(days).format(SQL_DATE_TIME);

        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql))
        {
            ps.setString(1, cutoff);

            try (ResultSet rs = ps.executeQuery())
            {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
        catch (SQLException e)
        {
            throw new DataAccessException("Could not count overdue loans", e);
        }
    }

    public List<String[]> findOpenLoans()
    {
        List<String[]> loans = new ArrayList<>();

        String sql =
                "SELECT item_id, member_id, borrowed_at " +
                        "FROM loans WHERE returned_at IS NULL";

        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery())
        {
            while (rs.next())
            {
                loans.add(new String[]{
                        rs.getString("item_id"),
                        rs.getString("member_id"),
                        rs.getString("borrowed_at")
                });
            }
        }
        catch (SQLException e)
        {
            throw new DataAccessException("Could not retrieve open loans", e);
        }

        return loans;
    }

    public List<String[]> history()
    {
        List<String[]> history = new ArrayList<>();

        String sql =
                "SELECT loans.borrowed_at, items.title, members.name, " +
                        "CASE WHEN loans.returned_at IS NULL " +
                        "THEN '(on loan)' " +
                        "ELSE loans.returned_at END AS return_time " +
                        "FROM loans " +
                        "JOIN items ON loans.item_id = items.id " +
                        "JOIN members ON loans.member_id = members.id " +
                        "ORDER BY loans.borrowed_at DESC";

        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery())
        {
            while (rs.next())
            {
                history.add(new String[]{
                        rs.getString("borrowed_at"),
                        rs.getString("title"),
                        rs.getString("name"),
                        rs.getString("return_time")
                });
            }
        }
        catch (SQLException e)
        {
            throw new DataAccessException("Could not retrieve loan history", e);
        }

        return history;
    }
}