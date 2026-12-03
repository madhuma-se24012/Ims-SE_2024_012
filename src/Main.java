
package lms;

import lms.exception.ItemNotAvailableException;
import lms.exception.MemberNotFoundException;
import lms.model.Book;
import lms.model.DVD;
import lms.model.Magazine;
import lms.model.Student;
import lms.model.Staff;
import lms.service.Library;

public class Main {

    static void attempt(Library library, String itemId, String memberId) {
        try {
            library.borrowItem(itemId, memberId);

        } catch (ItemNotAvailableException e) {
            System.out.println("Cannot borrow: " + e.getMessage());

        } catch (MemberNotFoundException e) {
            System.out.println("Unknown member: " + e.getMemberId());

        } finally {
            System.out.println(
                    "(attempt finished: item " + itemId
                            + ", member " + memberId + ")"
            );
        }
    }

    public static void main(String[] args) {

        Library library = new Library();

        library.addItem(
                new Book("B001", "Clean Code", "Robert C. Martin")
        );
        library.addItem(
                new DVD("D001", "Introduction to Algorithms", 120)
        );
        library.addItem(
                new Magazine("M001", "Software Weekly", 1)
        );
        library.addItem(
                new Book("B003", "Design Patterns", "Erich Gamma")
        );
        library.addItem(
                new Book("B004", "Head First Java", "Kathy Sierra")
        );

        library.addMember(
                new Student("M001", "Nadeesha Perera")
        );
        library.addMember(
                new Staff("M002", "Mr. Kasun Silva")
        );

        System.out.println("--- 1. Success ---");
        attempt(library, "B001", "M001");

        System.out.println("--- 2. Already on loan ---");
        attempt(library, "B001", "M002");

        System.out.println("--- 3. Unknown member ---");
        attempt(library, "D001", "M999");

        System.out.println("--- 4. Unknown item ---");
        attempt(library, "X404", "M001");

        System.out.println("--- 5. Returning item not on loan ---");
        try {
            library.returnItem("D001");
        } catch (ItemNotAvailableException e) {
            System.out.println("Cannot return: " + e.getMessage());
        }

        System.out.println("--- 6. Bad data ---");
        try {
            new Book("B002", " ", "Someone");
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid book: " + e.getMessage());
        }

        System.out.println("--- 7. Student borrow limit ---");
        attempt(library, "M001", "M001");
        attempt(library, "B003", "M001");
        attempt(library, "B004", "M001");

        System.out.println("--- 8. Return frees a slot ---");
        try {
            library.returnItem("B001");
        } catch (ItemNotAvailableException e) {
            System.out.println("Cannot return: " + e.getMessage());
        }

        attempt(library, "B004", "M001");
    }
}
