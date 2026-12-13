
package lms.service;

import lms.exception.ItemNotAvailableException;
import lms.exception.MemberNotFoundException;
import lms.model.LibraryItem;
import lms.model.Member;
import lms.model.Loanable;
import lms.model.Reservable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Library
{

    private final List<LibraryItem> items = new ArrayList<>();
    private final List<Member> members = new ArrayList<>();

    public Library()
    {
    }

    public void addItem(LibraryItem item)
    {
        if (item == null)
        {
            throw new IllegalArgumentException("Item cannot be null");
        }

        if (hasItem(item.getId()))
        {
            throw new IllegalArgumentException("Item ID already exists");
        }

        items.add(item);
    }

    public void addMember(Member member)
    {
        if (member == null)
        {
            throw new IllegalArgumentException("Member cannot be null");
        }

        members.add(member);
    }

    public boolean hasItem(String id)
    {
        for (LibraryItem item : items)
        {
            if (item.getId().equals(id))
            {
                return true;
            }
        }
        return false;
    }

    public boolean hasMember(String memberId)
    {
        for (Member member : members)
        {
            if (member.getMemberId().equals(memberId))
            {
                return true;
            }
        }
        return false;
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

    public LibraryItem findItem(String itemId)
            throws ItemNotAvailableException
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

    public void borrowItem(String itemId, String memberId)
            throws ItemNotAvailableException {

        LibraryItem item = findItem(itemId);
        Member member = findMember(memberId);

        item.loan(member);
    }

    public void returnItem(String itemId)
            throws ItemNotAvailableException {

        LibraryItem item = findItem(itemId);
        item.returnItem();
    }

    public void lend(Loanable thing, Member member)
            throws ItemNotAvailableException {

        thing.loan(member);
    }

    public void reserveIfPossible(LibraryItem item, Member member) {

        if (item instanceof Reservable reservable) {
            reservable.reserve(member);
        } else {
            throw new IllegalArgumentException(
                    "This item cannot be reserved"
            );
        }
    }

    public void streamIfPossible(LibraryItem item) {
        item.stream();
    }

    public List<LibraryItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public List<Member> getMembers() {
        return Collections.unmodifiableList(members);
    }

    public List<Member> getMembersByActivity() {
        List<Member> sortedMembers = new ArrayList<>(members);
        Collections.sort(sortedMembers);
        return Collections.unmodifiableList(sortedMembers);
    }

    public List<Double> getLateFees(int daysLate) {
        List<Double> fees = new ArrayList<>();

        for (LibraryItem item : items) {
            fees.add(item.calculateLateFee(daysLate));
        }

        return Collections.unmodifiableList(fees);
    }
}
