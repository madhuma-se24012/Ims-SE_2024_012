package lms;

import lms.model.*;
import lms.service.Library;
import lms.service.LibraryController;
import lms.ui.MainFrame;

import javax.swing.SwingUtilities;

public class GuiMain
{

    public static void main(String[] args)
    {

        Library library = new Library();

        library.addItem(
                new Book("B001", "Clean Code", "Robert Martin"));

        library.addItem(
                new Book("B003", "Design Patterns", "Erich Gamma"));

        library.addItem(
                new Book("B004", "Head First Java", "Kathy Sierra"));

        library.addItem(
                new DVD("D001", "Java Tutorial", 120));

        library.addItem(
                new Magazine("M001", "Tech Monthly", 42));

        library.addMember(
                new Student("S001", "Nadeesha Perera"));

        library.addMember(
                new Staff("ST001", "Kamal Silva"));

        try
        {
            library.borrowItem("B001", "S999");
        }
        catch (Exception e)
        {
            System.out.println(e.getClass().getName() + ": " + e.getMessage());
        }

        try
        {
            library.borrowItem("B001", "S999");
        }
        catch (Exception e)
        {
            System.out.println(e.getClass().getName() + ": " + e.getMessage());
        }
        LibraryController controller = new LibraryController(library);

        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame(controller);
            frame.setVisible(true);
        });
    }
}
