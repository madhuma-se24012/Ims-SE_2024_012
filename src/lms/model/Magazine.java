package lms.model;

public class Magazine extends LibraryItem
{
    private int issueNumber;

    public Magazine(String id, String title, int issueNumber)
    {
        super(id, title);
        setIssueNumber(issueNumber);
public class Magazine extends LibraryItem {

    private int issueNumber;

    public Magazine(String id, String title, int issueNumber) {
        super(id, title);
        this.issueNumber = issueNumber;
    }

    public int getIssueNumber()
    {
        return issueNumber;
    }

    public void setIssueNumber(int issueNumber)
    {
        if (issueNumber <= 0)
        {
            throw new IllegalArgumentException("Issue number must be greater than zero.");
        }
        this.issueNumber = issueNumber;
    }

    @Override
    public double calculateLateFee(int daysLate)
    {
        return daysLate * 5.0;
    }
}
