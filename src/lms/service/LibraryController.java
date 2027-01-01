package lms.service;

import lms.dao.ItemDAO;
import lms.dao.LoanDAO;
import lms.dao.MemberDAO;
import lms.exception.DataAccessException;
import lms.exception.ItemNotAvailableException;
import lms.exception.MemberNotFoundException;
import lms.model.*;

import java.util.List;
import java.util.Locale;
import java.util.Map;

public class LibraryController
{
    private static final int DEFAULT_LOAN_DAYS = 14;

    private final Library library;
    private final ItemDAO itemDAO;
    private final MemberDAO memberDAO;
    private final LoanDAO loanDAO;

    public LibraryController(Library library, ItemDAO itemDAO,
                             MemberDAO memberDAO, LoanDAO loanDAO)
    {
        this.library = library;
        this.itemDAO = itemDAO;
        this.memberDAO = memberDAO;
        this.loanDAO = loanDAO;
    }

    public void loadFromDatabase()
    {
        itemDAO.findAll().forEach(library::addItem);
        memberDAO.findAll().forEach(library::addMember);

        for (String[] loan : loanDAO.findOpenLoans())
        {
            try
            {
                library.borrowItem(loan[0], loan[1]);
            }
            catch (ItemNotAvailableException e)
            {
                throw new DataAccessException("Could not restore the loan of " + loan[0], e);
            }
        }
    }

    public synchronized void addItem(String type, String id, String title, String detail)
    {
        requireFields(type, id, title, detail);
        id = id.trim();

        if (library.hasItem(id))
        {
            throw new IllegalArgumentException("Item ID already exists");
        }

        LibraryItem item = createItem(type.trim(), id, title.trim(), detail.trim());

        itemDAO.insert(item);
        library.addItem(item);
    }

    private LibraryItem createItem(String type, String id, String title, String detail)
    {
        return switch (type.toLowerCase(Locale.ROOT))
        {
            case "book" -> new Book(id, title, detail);
            case "dvd" -> new DVD(id, title, positiveNumber(detail, "Duration"));
            case "magazine" -> new Magazine(id, title, positiveNumber(detail, "Issue number"));
            default -> throw new IllegalArgumentException("Invalid item type");
        };
    }

    private int positiveNumber(String text, String name)
    {
        try
        {
            int number = Integer.parseInt(text);

            if (number > 0)
            {
                return number;
            }
        }
        catch (NumberFormatException e)
        {

        }
        throw new IllegalArgumentException(name + " must be a whole number greater than zero");
    }

    private void requireFields(String... values)
    {
        for (String value : values)
        {
            if (value == null || value.isBlank())
            {
                throw new IllegalArgumentException("All fields are required");
            }
        }
    }

    public synchronized void addMember(String type, String id, String name)
    {
        requireFields(type, id, name);
        id = id.trim();

        if (library.hasMember(id))
        {
            throw new IllegalArgumentException("Member ID already exists");
        }

        Member member = type.equalsIgnoreCase("Staff")
                ? new Staff(id, name.trim())
                : new Student(id, name.trim());

        memberDAO.insert(member);
        library.addMember(member);
    }

    public synchronized void borrow(String itemId, String memberId)
            throws ItemNotAvailableException, MemberNotFoundException
    {
        library.borrowItem(itemId, memberId);

        try
        {
            loanDAO.recordLoan(itemId, memberId);
        }
        catch (DataAccessException e)
        {
            library.returnItem(itemId);
            throw e;
        }
    }

    public synchronized void giveBack(String itemId) throws ItemNotAvailableException
    {
        library.returnItem(itemId);
        loanDAO.recordReturn(itemId);
    }

    public int loanDays()
    {
        return Integer.getInteger("lms.loan.days", DEFAULT_LOAN_DAYS);
    }

    public int countOverdue()
    {
        return loanDAO.countOverdue(loanDays());
    }

    public List<String[]> loanHistory()
    { return loanDAO.history(); }

    public List<LibraryItem> getItems()
    { return library.getItems(); }

    public List<Member> getMembers()
    { return library.getMembers(); }

    public List<LibraryItem> search(String keyword)
    {
        if (keyword == null || keyword.isBlank())
        {
            return library.getItems();
        }
        return library.searchItems(keyword);
    }

    public List<LibraryItem> getAvailableItems()
    { return library.getAvailableItems(); }

    public Map<String, Long> getLoansPerMember()
    { return library.getLoansPerMember(); }

    public List<Member> getTopActiveMembers()
    { return library.getTopActiveMembers(); }

    public String loanReport()
    {
        StringBuilder sb = new StringBuilder("Items currently on loan:\n");

        library.getLoansPerMember().forEach((name, count) ->
                sb.append(name).append(": ").append(count).append("\n"));

        sb.append("\nAvailable: ").append(library.getAvailableItems().size());
        return sb.toString();
    }
}
