package lms.model;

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

    public String getAuthor()
    {
        return author;
    }

    public void setAuthor(String author)
    {
        if (author == null || author.isBlank())
        {
        if (author == null || author.isBlank()) {
            throw new IllegalArgumentException("Author cannot be blank");
        }
        this.author = author;
    }


    @Override
    public double calculateLateFee(int daysLate)
    {
        return daysLate * 10.0;
    }


    @Override
    public void reserve(Member m)
    {

        if (reservedBy == null)
        {
            reservedBy = m;

            System.out.println(
                    getTitle() + " reserved for " + m.getName());
        }
        else
        {
            System.out.println(getTitle() + " is already reserved.");
        }
    @Override
    public void reserve(Member member)
    {

        if (reservedBy != null) {
            System.out.println(getTitle() + " is already reserved.");
            return;
        }

        reservedBy = member;

        System.out.println(getTitle() + " reserved for " + member.getName());
    }

    @Override
    public void cancelReservation()
    {
        reservedBy = null;

        if (reservedBy == null)
        {
            System.out.println(getTitle() + " has no reservation.");
            return;
        }

        reservedBy = null;

        System.out.println(getTitle() + " reservation cancelled.");
    }

    @Override
    public boolean isReserved()
    {
        return reservedBy != null;
    }
}
