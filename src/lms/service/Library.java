package lms.service;

import lms.exception.ItemNotAvailableException;
import lms.exception.MemberNotFoundException;
import lms.model.Book;
import lms.model.LibraryItem;
import lms.model.Member;
import lms.model.Loanable;
import lms.model.Reservable;

import java.util.ArrayList;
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

    public synchronized void addItem(LibraryItem item)
    {
        items.add(item);
    }

    public synchronized void addMember(Member member)
    {
        members.add(member);
    }

    public synchronized boolean hasItem(String id)
    {
        return items.exists(id);
    }

    public synchronized boolean hasMember(String memberId)
    {
        return members.exists(memberId);
    }

    public synchronized Member findMember(String memberId)
    {
        return members.findById(memberId)
                .orElseThrow(() -> new MemberNotFoundException(memberId));
    }

    public synchronized LibraryItem findItem(String itemId)
            throws ItemNotAvailableException
    {
        return items.findById(itemId).orElseThrow(() -> new ItemNotAvailableException("No item with id '" + itemId + "'"));
    }

    public synchronized void borrowItem(String itemId, String memberId)
            throws ItemNotAvailableException
    {
        LibraryItem item = findItem(itemId);
        Member member = findMember(memberId);

        item.loan(member);
    }

    public synchronized void returnItem(String itemId)
            throws ItemNotAvailableException
    {
        findItem(itemId).returnItem();
    }

    public void lend(Loanable thing, Member member)
            throws ItemNotAvailableException
    {
        thing.loan(member);
    }

    public void reserveIfPossible(LibraryItem item, Member member)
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

    public synchronized List<LibraryItem> getItems()
    {
        return new ArrayList<>(items.findAll());
    }

    public synchronized List<Member> getMembers()
    {
        return new ArrayList<>(members.findAll());
    }

    public synchronized List<Member> getMembersByActivity()
    {
        return members.findAll()
                .stream()
                .sorted()
                .collect(Collectors.toList());
    }

    public synchronized List<Double> getLateFees(int daysLate)
    {
        return items.findAll()
                .stream()
                .map(item -> item.calculateLateFee(daysLate))
                .collect(Collectors.toList());
    }

    public synchronized List<LibraryItem> searchItems(String keyword)
    {
        final String searchText = (keyword == null ? "" : keyword).trim().toLowerCase(Locale.ROOT);

        return items.search(item ->
        {
            boolean matchesTitle =
                    item.getTitle().toLowerCase(Locale.ROOT)
                            .contains(searchText);

            boolean matchesId =
                    item.getId().toLowerCase(Locale.ROOT)
                            .contains(searchText);

            boolean matchesAuthor = item instanceof Book book
                    && book.getAuthor().toLowerCase(Locale.ROOT)
                    .contains(searchText);

            return matchesTitle || matchesId || matchesAuthor;
        });
    }

    public synchronized List<LibraryItem> getAvailableItems()
    {
        return items.search(item -> !item.isBorrowed())
                .stream()
                .sorted(Comparator.comparing(LibraryItem::getTitle))
                .collect(Collectors.toList());
    }

    public synchronized Map<String, Long> getLoansPerMember()
    {
        return items.search(LibraryItem::isBorrowed)
                .stream()
                .collect(Collectors.groupingBy(
                        item -> item.getBorrower().getName(),
                        TreeMap::new,
                        Collectors.counting()));
    }

    public synchronized List<Member> getTopActiveMembers()
    {
        return members.findAll()
                .stream()
                .sorted()
                .limit(3)
                .collect(Collectors.toList());
    }
}
