package lms.dao;

import lms.exception.DataAccessException;
import lms.model.Member;
import lms.model.Staff;
import lms.model.Student;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MemberDAO
{
    public void insert(Member member)
    {

        String sql =
                "INSERT INTO members (id, name, type) " +
                        "VALUES (?, ?, ?)";

        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql))
        {

            ps.setString(1, member.getMemberId());
            ps.setString(2, member.getName());
            ps.setString(3, member.getClass().getSimpleName()
                    .toUpperCase());

            ps.executeUpdate();

        }
        catch (SQLException e)
        {
            throw new DataAccessException("Could not insert member: " + member.getMemberId(), e);
        }
    }

    public List<Member> findAll()
    {

        List<Member> members = new ArrayList<>();

        String sql = "SELECT * FROM members";

        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery())
        {

            while (rs.next())
            {

                String id = rs.getString("id");
                String name = rs.getString("name");
                String type = rs.getString("type");

                Member member;

                switch (type)
                {

                    case "STUDENT":
                        member = new Student(id, name);
                        break;

                    case "STAFF":
                        member = new Staff(id, name);
                        break;

                    default:
                        throw new IllegalArgumentException(
                                "Unknown member type: " + type
                        );
                }

                members.add(member);
            }

        } catch (SQLException | IllegalArgumentException e)
        {
            throw new DataAccessException(
                    "Could not retrieve members", e
            );
        }

        return members;
    }
}
