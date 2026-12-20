package lms.service;

import lms.exception.ItemNotAvailableException;
import lms.exception.MemberNotFoundException;
import lms.model.Book;
import lms.model.LibraryItem;
import lms.model.Member;
import lms.model.Loanable;
import lms.model.Reservable;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class Library
{

    private final Repository<LibraryItem> items =
            new Repository<>(LibraryItem::getId);

    private final Repository<Member> members =
            new Repository<>(Member::getMemberId);

    public Library()
    {

    }

    public void addItem(LibraryItem item)
    {
        items.add(item);
    }

    public void addMember(Member member)
    {
        members.add(member);
    }

    public boolean hasItem(String id)
    {
        return items.exists(id);
    }

    public boolean hasMember(String memberId)
    {
        return members.exists(memberId);
    }

    public Member findMember(String memberId)
    {
        return members.findById(memberId)
              .orElseThrow(() -> new MemberNotFoundException(memberId));
    }


    public LibraryItem findItem(String itemId)
            throws ItemNotAvailableException
    {

        return items.findById(itemId)
                .orElseThrow(() ->
                        new ItemNotAvailableException("No item with id '" + itemId + "'"));
    }

    public void borrowItem(String itemId, String memberId)
            throws ItemNotAvailableException
    {

        LibraryItem item = findItem(itemId);
        Member member = findMember(memberId);

        item.loan(member);
    }

    public void returnItem(String itemId)
            throws ItemNotAvailableException
    {

        LibraryItem item = findItem(itemId);
        item.returnItem();

    }

    public void lend(Loanable thing, Member member)
            throws ItemNotAvailableException
    {

        thing.loan(member);
    }

    public void reserveIfPossible(
            LibraryItem item, Member member)
    {

        if (item instanceof Reservable reservable)
        {
            reservable.reserve(member);
        }
        else
        {
            throw new IllegalArgumentException("This item cannot be reserved");
        }
    }
    public List<LibraryItem> getItems()
    {
        return items.findAll();
    }

    public List<Member> getMembers()
    {
        return members.findAll();
    }

    public List<Member> getMembersByActivity()
    {
        return members.findAll()
                .stream()
                .sorted()
                .collect(Collectors.toList());
    }

    public List<Double> getLateFees(int daysLate)
    {
        return items.findAll()
                .stream()
                .map(item -> item.calculateLateFee(daysLate))
                .collect(Collectors.toList());
    }

    public List<LibraryItem> searchItems(String keyword)
    {
        final String searchText =
                (keyword == null ? "" : keyword)
                        .trim()
                        .toLowerCase(Locale.ROOT);

        return items.search(item ->
        {
            boolean matchesTitle =
                    item.getTitle().toLowerCase(Locale.ROOT)
                            .contains(searchText);

            boolean matchesId =
                    item.getId().toLowerCase(Locale.ROOT)
                            .contains(searchText);

            boolean matchesAuthor = false;

            if (item instanceof Book book)
            {
                matchesAuthor =
                        book.getAuthor().toLowerCase(Locale.ROOT)
                                .contains(searchText);
            }

            return matchesTitle || matchesId || matchesAuthor;
        });
    }

    public List<LibraryItem> getAvailableItems()
    {
        return items.search(item -> !item.isBorrowed())
                .stream()
                .sorted(Comparator.comparing(LibraryItem::getTitle))
                .collect(Collectors.toList());
    }

    public Map<String, Long> getLoansPerMember()
    {
        return items.search(LibraryItem::isBorrowed)
                .stream()
                .collect(Collectors.groupingBy(
                        item -> item.getBorrower().getName(),
                        TreeMap::new,
                        Collectors.counting()));
    }

    public List<Member> getTopActiveMembers()
    {
        return members.findAll()
                .stream()
                .sorted()
                .limit(3)
                .collect(Collectors.toList());
    }

}