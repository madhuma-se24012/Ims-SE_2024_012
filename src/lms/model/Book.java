package lms.model;
import javax.swing.*;


public class Book extends LibraryItem implements Reservable
{

    private String author;
    private Member reservedBy;

    public Book(String id, String title, String author)
    {
        super(id, title);
        setAuthor(author);
        this.reservedBy = null;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author)
    {
        if (author == null || author.isBlank())
        {
            throw new IllegalArgumentException("Author cannot be blank");
        }
        this.author = author;
    }

    @Override
    public double calculateLateFee(int daysLate) {
        return daysLate * 10.0;
    }

    @Override
    public void reserve(Member member)
    {
        if (member == null)
        {
            throw new IllegalArgumentException("Member cannot be null");
        }

        if (reservedBy != null)
        {
            return;
        }

        reservedBy = member;
    }

    @Override
    public void cancelReservation()
    {
        if (reservedBy == null)
        {
            return;
        }

        reservedBy = null;
    }

    @Override
    public boolean isReserved() {
        return reservedBy != null;
    }
}
