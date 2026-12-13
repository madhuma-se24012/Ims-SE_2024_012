
package lms;

import lms.model.Book;
import lms.model.DVD;
import lms.model.Magazine;
import lms.model.Student;
import lms.model.Staff;
import lms.service.Library;
import lms.service.LibraryController;
import lms.ui.MainFrame;

import javax.swing.SwingUtilities;

public class GuiMain {

    public static void main(String[] args) {

        Library library = new Library();

        library.addItem(
                new Book("B001", "Clean Code", "Robert Martin"));

        library.addItem(
                new DVD("D001", "Java Tutorial", 120));

        library.addItem(
                new Magazine("M001", "Tech Monthly", 42));

        library.addMember(
                new Student("S001", "Nadeesha Perera"));

        library.addMember(
                new Staff("ST001", "Kamal Silva"));

        LibraryController controller =
                new LibraryController(library);

        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame(controller);
            frame.setVisible(true);
        });
    }
}
