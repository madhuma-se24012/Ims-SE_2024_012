package lms;

import lms.model.Book;
import lms.model.DVD;
import lms.model.Magazine;
import lms.model.Student;
import lms.model.Staff;
import lms.service.Library;

public class Main {

    public static void main(String[] args) {

        Library library = new Library();


        Book book1 = new Book("B001", "Clean Code", "Robert C. Martin");

        DVD dvd1 = new DVD("D001", "Introduction to Algorithms", 120);

        Magazine magazine1 = new Magazine("M001", "Software Weekly", 1);

        Student student1 = new Student("M001", "Nadeesha Perera");

        Staff staff1 = new Staff("M002", "Mr. Kasun Silva");

        library.addItem(book1);
        library.addItem(dvd1);
        library.addItem(magazine1);

        library.addMember(student1);
        library.addMember(staff1);

        library.printAllLateFees(3);

        System.out.println();

        System.out.println("--- Loans ---");

        library.lend(book1, student1);

        library.lend(book1, staff1);

        library.lend(dvd1, staff1);
        library.lend(magazine1, staff1);

        System.out.println();

        System.out.println("--- Reservations ---");

        library.reserveIfPossible(book1, staff1);
        library.reserveIfPossible(dvd1, staff1);

        System.out.println();

        library.printMembersByActivity();
    }
}
