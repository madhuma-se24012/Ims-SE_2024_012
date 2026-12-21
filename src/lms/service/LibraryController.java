
package lms.service;

import lms.exception.ItemNotAvailableException;
import lms.exception.MemberNotFoundException;
import lms.model.Book;
import lms.model.DVD;
import lms.model.Magazine;
import lms.model.LibraryItem;
import lms.model.Member;

import java.util.List;
import java.util.Locale;
import java.util.Map;

public class LibraryController
{

    private final Library library;

    public LibraryController(Library library)
    {
        this.library = library;
    }

    public void addItem(
            String type,
            String id,
            String title,
            String detail)
    {

        if (type == null || type.isBlank()
                || id == null || id.isBlank()
                || title == null || title.isBlank()
                || detail == null || detail.isBlank())
        {
            throw new IllegalArgumentException("All fields are required");
        }

        id = id.trim();
        title = title.trim();
        detail = detail.trim();

        if (library.hasItem(id))
        {
            throw new IllegalArgumentException("Item ID already exists");
        }

        LibraryItem item;

        switch (type.trim().toLowerCase(Locale.ROOT))
        {

            case "book":
                item = new Book(id, title, detail);
                break;

            case "dvd":

                int duration;

                try
                {
                    duration = Integer.parseInt(detail);
                }
                catch (NumberFormatException e)
                {
                    throw new IllegalArgumentException("Duration must be a whole number");
                }

                if (duration <= 0)
                {
                    throw new IllegalArgumentException("DVD duration must be greater than zero.");
                }

                item = new DVD(id, title, duration);
                break;

            case "magazine":

                int issue;

                try
                {
                    issue = Integer.parseInt(detail);
                }
                catch (NumberFormatException e)
                {
                    throw new IllegalArgumentException("Issue number must be a whole number");
                }

                if (issue <= 0)
                {
                    throw new IllegalArgumentException("Issue number must be greater than zero");
                }

                item = new Magazine(id, title, issue);
                break;

            default:
                throw new IllegalArgumentException("Invalid item type");
        }

        library.addItem(item);
    }

    public void borrow(String itemId, String memberId)
            throws ItemNotAvailableException,
            MemberNotFoundException
    {
        library.borrowItem(itemId, memberId);
    }

    public void giveBack(String itemId)
            throws ItemNotAvailableException
    {
        library.returnItem(itemId);
    }

    public List<LibraryItem> getItems()
    {
        return library.getItems();
    }

    public List<Member> getMembers()
    {
        return library.getMembers();
    }

    public List<LibraryItem> search(String keyword)
    {
        if (keyword == null || keyword.isBlank())
        {
            return library.getItems();
        }

        return library.searchItems(keyword);
    }

    public List<LibraryItem> getAvailableItems()
    {
        return library.getAvailableItems();
    }

    public Map<String, Long> getLoansPerMember()
    {
        return library.getLoansPerMember();
    }

    public List<Member> getTopActiveMembers()
    {
        return library.getTopActiveMembers();
    }

    public String loanReport()
    {
        StringBuilder sb = new StringBuilder("Items currently on loan:\n");

        library.getLoansPerMember().forEach((name, count) ->
                sb.append(name).append(": ").append(count).append("\n"));

        sb.append("\nAvailable: ")
                .append(library.getAvailableItems().size());

        return sb.toString();
    }

}