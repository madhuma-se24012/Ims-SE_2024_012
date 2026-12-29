package lms.dao;

import lms.exception.DataAccessException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class Database
{
    public static Connection getConnection()
    {
        try
        {
           String url = System.getProperty("lms.db.url","jdbc:sqlite:lms.db");
           Connection con = DriverManager.getConnection(url);

           try(Statement stmt = con.createStatement())
           {
               stmt.execute("PRAGMA foreign_keys = ON");
           }
           return con;
        }
        catch (SQLException e)
        {
            throw new DataAccessException("Database connection failed",e);
        }
    }


    public static void init()
    {
        String itemsTable =
                "CREATE TABLE IF NOT EXISTS items (" +
                        "id TEXT PRIMARY KEY, " +
                        "type TEXT NOT NULL, " +
                        "title TEXT NOT NULL, " +
                        "detail TEXT)";

        String membersTable =
                "CREATE TABLE IF NOT EXISTS members (" +
                        "id TEXT PRIMARY KEY, " +
                        "name TEXT NOT NULL, " +
                        "type TEXT NOT NULL)";

        String loansTable =
                "CREATE TABLE IF NOT EXISTS loans (" +
                        "item_id TEXT NOT NULL, " +
                        "member_id TEXT NOT NULL, " +
                        "borrowed_at TEXT DEFAULT CURRENT_TIMESTAMP, " +
                        "returned_at TEXT, " +
                        "PRIMARY KEY (item_id, borrowed_at), " +
                        "FOREIGN KEY (item_id) REFERENCES items(id), " +
                        "FOREIGN KEY (member_id) REFERENCES members(id))";

        try (Connection con = getConnection();
             Statement stmt = con.createStatement())
        {

            stmt.execute(itemsTable);
            stmt.execute(membersTable);
            stmt.execute(loansTable);

        }
            catch (SQLException e)
        {
            throw new DataAccessException(
                    "Database initialization failed", e);
        }
    }
}


