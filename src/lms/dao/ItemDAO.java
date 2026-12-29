package lms.dao;

import lms.exception.DataAccessException;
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

public class ItemDAO
{
    public void insert(LibraryItem item)
    {

        String sql =
                "INSERT INTO items (id, type, title, detail) " +
                        "VALUES (?, ?, ?, ?)";

        String detail = "";

        if (item instanceof Book book)
        {
            detail = book.getAuthor();

        }
        else if (item instanceof DVD dvd)
        {
            detail = String.valueOf(dvd.getDurationMinutes());

        }
        else if (item instanceof Magazine magazine)
        {
            detail = String.valueOf(magazine.getIssueNumber());
        }

        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql))
        {

            ps.setString(1, item.getId());
            ps.setString(2, item.getClass().getSimpleName());
            ps.setString(3, item.getTitle());
            ps.setString(4, detail);

            ps.executeUpdate();

        }
        catch (SQLException e)
        {
            throw new DataAccessException("Could not insert item: " + item.getId(), e);
        }
    }

    public List<LibraryItem> findAll()
    {

        List<LibraryItem> items = new ArrayList<>();

        String sql = "SELECT * FROM items";

        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery())
        {

            while (rs.next())
            {

                String id = rs.getString("id");
                String type = rs.getString("type");
                String title = rs.getString("title");
                String detail = rs.getString("detail");

                LibraryItem item;

                switch (type)
                {

                    case "Book":
                        item = new Book(id, title, detail);
                        break;

                    case "DVD":
                        item = new DVD(
                                id, title, Integer.parseInt(detail)
                        );
                        break;

                    case "Magazine":
                        item = new Magazine(
                                id, title, Integer.parseInt(detail)
                        );
                        break;

                    default:
                        throw new IllegalArgumentException(
                                "Unknown item type: " + type
                        );
                }

                items.add(item);
            }

        }
        catch (SQLException | IllegalArgumentException e) {
            throw new DataAccessException(
                    "Could not retrieve items", e
            );
        }

        return items;
    }
}

