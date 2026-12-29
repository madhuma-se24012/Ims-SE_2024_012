package lms;

import lms.dao.Database;
import lms.dao.ItemDAO;
import lms.dao.LoanDAO;
import lms.dao.MemberDAO;
import lms.exception.DataAccessException;
import lms.model.Book;
import lms.model.LibraryItem;
import lms.model.Member;
import lms.model.Student;

import java.util.List;

public class DaoDemo
{
    public static void main(String[] args) throws InterruptedException
    {

        System.setProperty("lms.db.url", "jdbc:sqlite:demo.db");

        Database.init();

        ItemDAO itemDAO = new ItemDAO();
        MemberDAO memberDAO = new MemberDAO();
        LoanDAO loanDAO = new LoanDAO();


        System.out.println("===== JDBC DAO DEMO =====");

        String suffix = String.valueOf(System.currentTimeMillis());

        Book book = new Book(
                "B" + suffix,
                "Clean Code",
                "Robert Martin");

        Student student = new Student(
                "S" + suffix,
                "Nadeesha Perera");

        itemDAO.insert(book);

        System.out.println("\nItem inserted successfully.");

        memberDAO.insert(student);

        System.out.println("Member inserted successfully.");

        System.out.println("\n===== ALL ITEMS =====");

        List<LibraryItem> items = itemDAO.findAll();

        for (LibraryItem item : items) {
            System.out.println(item);
        }

        System.out.println("\n===== ALL MEMBERS =====");
        for (Member member : memberDAO.findAll())
        {
            System.out.println(member);
        }

        loanDAO.recordLoan(book.getId(), student.getMemberId());

        System.out.println("\nLoan recorded successfully.");

        System.out.println("\n===== OPEN LOANS =====");

        List<String[]> openLoans = loanDAO.findOpenLoans();

        for (String[] loan :loanDAO.findOpenLoans())
        {

            System.out.println(
                    "Item ID: " + loan[0] +
                            ", Member ID: " + loan[1] +
                            ", Borrowed At: " + loan[2]);
        }

        loanDAO.recordReturn(book.getId());

        System.out.println("\nReturn recorded successfully.");


        System.out.println("\n--- Open loans after return: "+
                loanDAO.findOpenLoans().size());

        List<String[]> history = loanDAO.history();

        for (String[] row : history)
        {
            System.out.println(String.join(" | ", row));
        }

        Thread.sleep(1100);

        System.out.println("--- foreign key check: loan for a member that does not exist ---");
        try {
            loanDAO.recordLoan(book.getId(), "NO_SUCH_MEMBER");
            System.out.println("ERROR: bad loan was accepted!");
        } catch (DataAccessException e) {
            System.out.println("Rejected: " + e.getMessage());
        }


    }
}



