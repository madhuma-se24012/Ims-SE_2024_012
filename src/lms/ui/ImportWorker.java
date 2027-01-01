package lms.ui;

import java.util.List;
import java.util.concurrent.ExecutionException;
import javax.swing.JButton;
import javax.swing.JProgressBar;
import javax.swing.SwingWorker;

public class ImportWorker extends SwingWorker<Integer, Integer>
{
    public interface BookAdder
    {
        boolean add(String id, String title, String author);
    }

    private static final String[][] BOOKS = {
            {"I001", "Design Patterns", "Erich Gamma"},
            {"I002", "The Pragmatic Programmer", "Andrew Hunt"},
            {"I003", "Code Complete", "Steve McConnell"},
            {"I004", "Java Concurrency in Practice", "Brian Goetz"},
            {"I005", "Domain-Driven Design", "Eric Evans"},
            {"I006", "Clean Architecture", "Robert C. Martin"},
            {"I007", "Head First Design Patterns", "Eric Freeman"},
            {"I008", "Algorithms", "Robert Sedge wick"},
            {"I009", "Operating System Concepts", "Abraham Silberschatz"},
            {"I010", "Database System Concepts", "Abraham Silberschatz"}
    };

    private final BookAdder adder;
    private final JProgressBar bar;
    private final JButton button;
    private final JButton cancelButton;
    private final Runnable refreshTable;

    public ImportWorker(BookAdder adder, JProgressBar bar, JButton button, JButton cancelButton, Runnable refreshTable)
    {
        this.adder = adder;
        this.bar = bar;
        this.button = button;
        this.cancelButton = cancelButton;
        this.refreshTable = refreshTable;
    }

    @Override
    protected Integer doInBackground() throws InterruptedException {
        int added = 0;
        for (int i = 0; i < BOOKS.length; i++) {
            if (adder.add(BOOKS[i][0], BOOKS[i][1], BOOKS[i][2])) {
                added++;
            }
            publish((i + 1) * 100 / BOOKS.length);
            Thread.sleep(400);
        }
        return added;
    }

    @Override
    protected void process(List<Integer> percents) {
        bar.setValue(percents.get(percents.size() - 1));
    }

    @Override
    protected void done()
    {
        try
        {
            int count = get();
            bar.setValue(100);
            bar.setString("Imported " + count + " book(s)");

        }
        catch (InterruptedException e)
        {
            Thread.currentThread().interrupt();
            bar.setString("Import interrupted");

        }
        catch (ExecutionException e)
        {
            Throwable cause = e.getCause();

            bar.setString("Import failed: " +
                    (cause != null ? cause.getMessage() : e.getMessage()));

        }
        finally
        {
            button.setEnabled(true);
            refreshTable.run();
        }
    }
}