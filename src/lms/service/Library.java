
package lms.service;

import lms.model.Book;
import lms.model.DVD;
import lms.model.LibraryItem;
import lms.model.Magazine;
import lms.model.Member;
import lms.model.Loanable;
import lms.model.Reservable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Collections;

public class Library
{
    private final List<LibraryItem> items = new ArrayList<>();
    private final List<Member> members = new ArrayList<>();


    private List<LibraryItem> items;
    private List<Member> members;

    public Library()
    {
        items = new ArrayList<>();
        members = new ArrayList<>();
    }


    public void addItem(LibraryItem item)
    {
        items.add(item);
    }

    public void addItem(Book book)
    {
        items.add(book);
    }

    public void addItem(DVD dvd)
    {
        items.add(dvd);
    }

    public void addMember(Member member)
    {
        members.add(member);
    }

    public void listItems()
    {
        System.out.println("--- Items in the library ---");
    public void addItem(Magazine magazine)
    {
        items.add(magazine);
    }

    public void addMember(Member member)
    {
        members.add(member);
    }

    public void listItems()
    {
        for (LibraryItem item : items)
        {
            System.out.println(item);
        }
    }

    public void listMembers()
    {
        System.out.println("--- Registered members ---");
        for (Member member : members)
        {
            System.out.println(member.getName());
        }
    }

    public void printAllLateFees(int daysLate)
    {
        for (LibraryItem item : items)
        {
            System.out.println(item.getTitle() + ": "
                            + item.calculateLateFee(daysLate));
        }
    }

    public void printAllLateFees(int daysLate)
    {

        System.out.println("--- Late fees if " + daysLate + " day(s) late ---");

        for (LibraryItem item : items)
        {
            System.out.println(item.getTitle() + ": " + item.calculateLateFee(daysLate));
    public void streamIfPossible(LibraryItem item)
    {
        item.stream();
    }
    public void lend(Loanable thing, Member member)
    {
        thing.loan(member);
    }


    public void reserveIfPossible(LibraryItem item, Member member) {
        if (item instanceof Reservable r)
        {
            r.reserve(member);
        }
        else
        {
            System.out.println(item.getTitle() + " cannot be reserved.");
        }
    }


    public void printMembersByActivity()
    {
        List<Member> sortedMembers = new ArrayList<>(members);

        Collections.sort(sortedMembers);

        for (Member member : sortedMembers)
        {
            System.out.println(
                    member.getName()
                            + " (" + member.getBorrowedCount()
                            + " borrowed)");
        }
    }

    public Member findMember(String memberId)
    {
       for (Member member : members)
        {
        if (member.getMemberId().equals(memberId))
            {
               return member;
            }
        }
        throw new MemberNotFoundException(memberId);

   }


    public LibraryItem findItem(String itemId) throws ItemNotAvailableException
    {
        for (LibraryItem item : items)
        {
            if (item.getId().equals(itemId))
            {
                return item;
            }
        }
        throw new ItemNotAvailableException("No item with id '" + itemId + "'");
    }

    public void borrowItem(String itemId, String memberId) throws ItemNotAvailableException
    {
        LibraryItem item = findItem(itemId);
        Member member = findMember(memberId);
        item.loan(member);
    }

    public void returnItem(String itemId) throws ItemNotAvailableException
    {
        LibraryItem item = findItem(itemId);
        item.returnItem();
    }

    public void lend(Loanable thing, Member member) throws ItemNotAvailableException
    {
        thing.loan(member);
    }

    public void reserveIfPossible(LibraryItem item, Member member)
    {

        if (item instanceof Reservable r)
        {
            r.reserve(member);
        }
        else
        {
            System.out.println(item.getTitle() + " cannot be reserved.");
        }
    }

    public void printMembersByActivity()
    {

        List<Member> sortedMembers = new ArrayList<>(members);

        Collections.sort(sortedMembers);

        System.out.println("--- Members ranked by activity ---");

        for (Member member : sortedMembers) {
            System.out.println(member.getName() + " (" + member.getBorrowedCount() + " borrowed)");
        }
    }
}