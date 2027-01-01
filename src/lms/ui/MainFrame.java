package lms.ui;

import lms.model.Book;
import lms.model.DVD;
import lms.model.Magazine;
import lms.model.LibraryItem;
import lms.model.Member;

import lms.service.LibraryController;
import lms.service.OverdueChecker;
import lms.exception.ItemNotAvailableException;
import lms.exception.MemberNotFoundException;
import lms.exception.DataAccessException;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;

import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainFrame extends JFrame
{
    private static final long OVERDUE_CHECK_MILLIS = 5000;

    private final LibraryController controller;

    private final DefaultTableModel tableModel;
    private final JTable itemTable;

    private final JComboBox<String> typeCombo;
    private final JComboBox<String> memberCombo;

    private final JTextField idField;
    private final JTextField titleField;
    private final JTextField detailField;
    private final JTextField searchField;

    private final JLabel statusLabel;
    private final JLabel overdueLabel = new JLabel();
    private final JProgressBar progressBar = new JProgressBar(0, 100);
    private final JButton importButton = new JButton("Import Sample Books");
    private final JButton cancelImportButton =
            new JButton("Cancel Import");

    private ImportWorker importWorker;

    public MainFrame(LibraryController controller)
    {
        this.controller = controller;

        setTitle("Library Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                overdueExecutor.shutdownNow();
                if (importWorker != null && !importWorker.isDone()) {
                    importWorker.cancel(true);
                }
            }
        });

        setSize(1250, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(5, 5));

        JLabel heading = new JLabel("Library Management System", SwingConstants.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 20));

        searchField = new JTextField(22);
        JButton searchButton = new JButton("Search");

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(heading, BorderLayout.NORTH);
        topPanel.add(searchPanel, BorderLayout.SOUTH);

        String[] columns = {"ID", "Title", "Type", "Detail", "Status"};

        tableModel = new DefaultTableModel(columns, 0)
        {
            @Override
            public boolean isCellEditable(int row, int column)
            {
                return false;
            }
        };

        itemTable = new JTable(tableModel);
        itemTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel centerPanel = new JPanel(new BorderLayout(5, 5));
        centerPanel.add(topPanel, BorderLayout.NORTH);
        centerPanel.add(new JScrollPane(itemTable), BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);

        JPanel formPanel = new JPanel(new GridLayout(0, 2, 6, 8));
        formPanel.setBorder(new TitledBorder("Add Library Item"));

        typeCombo = new JComboBox<>(new String[]{"Book", "DVD", "Magazine"});
        idField = new JTextField();
        titleField = new JTextField();
        detailField = new JTextField();
        JButton addButton = new JButton("Add Item");

        formPanel.add(new JLabel("Type:"));
        formPanel.add(typeCombo);
        formPanel.add(new JLabel("ID:"));
        formPanel.add(idField);
        formPanel.add(new JLabel("Title:"));
        formPanel.add(titleField);
        formPanel.add(new JLabel("Detail:"));
        formPanel.add(detailField);
        formPanel.add(new JLabel(""));
        formPanel.add(addButton);

        JPanel libraryPanel = new JPanel(new GridLayout(0, 1, 0, 5));
        libraryPanel.setBorder(new TitledBorder("Library"));

        JButton memberButton = new JButton("New Member...");
        JButton reportButton = new JButton("Loan Report");
        JButton historyButton = new JButton("Loan History");

        libraryPanel.add(memberButton);
        libraryPanel.add(reportButton);
        libraryPanel.add(historyButton);
        libraryPanel.add(importButton);
        libraryPanel.add(cancelImportButton);

        cancelImportButton.setEnabled(false);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.add(libraryPanel, BorderLayout.NORTH);

        JPanel westPanel = new JPanel(new BorderLayout());
        westPanel.setPreferredSize(new Dimension(220, 0));
        westPanel.add(formPanel, BorderLayout.NORTH);
        westPanel.add(wrapper, BorderLayout.CENTER);
        add(westPanel, BorderLayout.WEST);

        statusLabel = new JLabel("Ready");
        memberCombo = new JComboBox<>();

        JButton topButton = new JButton("Top Active Members");
        JButton borrowButton = new JButton("Borrow");
        JButton returnButton = new JButton("Return");

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 5));
        actionPanel.add(topButton);
        actionPanel.add(new JLabel("Member:"));
        actionPanel.add(memberCombo);
        actionPanel.add(borrowButton);
        actionPanel.add(returnButton);

        progressBar.setStringPainted(true);
        progressBar.setPreferredSize(new Dimension(150, 20));

        JPanel progressPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        progressPanel.add(overdueLabel);
        progressPanel.add(progressBar);

        JPanel southPanel = new JPanel(new BorderLayout());
        southPanel.add(statusLabel, BorderLayout.WEST);
        southPanel.add(progressPanel, BorderLayout.CENTER);
        southPanel.add(actionPanel, BorderLayout.EAST);
        add(southPanel, BorderLayout.SOUTH);

        addButton.addActionListener(e -> onAdd());
        memberButton.addActionListener(e -> onNewMember());
        reportButton.addActionListener(e -> onLoanReport());
        historyButton.addActionListener(e -> onHistory());
        importButton.addActionListener(e -> onImport());
        topButton.addActionListener(e -> onTopMembers());
        borrowButton.addActionListener(e -> onBorrow());
        returnButton.addActionListener(e -> onReturn());
        searchButton.addActionListener(e -> onSearch());
        searchField.addActionListener(e -> onSearch());

        refreshMembers();
        refreshTable();
        startOverdueChecker();
    }

    private void startOverdueChecker()
    {
        int days = Integer.getInteger("lms.loan.days", 14);
        overdueExecutor.submit(new OverdueChecker(
                controller::countOverdue,
                count -> SwingUtilities.invokeLater(() ->
                        overdueLabel.setText(
                                "Overdue (>" + days + " days): " + count)),
                OVERDUE_CHECK_MILLIS
        ));
    }

    private void onImport()
    {
        importButton.setEnabled(false);
        cancelImportButton.setEnabled(true);

        progressBar.setString(null);
        progressBar.setValue(0);

        importWorker = new ImportWorker(
                this::importBook,
                progressBar,
                importButton,
                cancelImportButton,
                this::refreshTable
        );

        importWorker.execute();
    }
    private void cancelImport()
    {
        if (importWorker != null && !importWorker.isDone()) {
            importWorker.cancel(true);
            cancelImportButton.setEnabled(false);
        }
    }

    private boolean importBook(String id, String title, String author)
    {
        try
        {
            controller.addItem("Book", id, title, author);
            return true;
        }
        catch (IllegalArgumentException ex)
        {
            return false;
        }
    }

    private void onAdd()
    {
        try
        {
            controller.addItem(
                    (String) typeCombo.getSelectedItem(),
                    idField.getText().trim(),
                    titleField.getText().trim(),
                    detailField.getText().trim());

            refreshTable();
            statusLabel.setText("Item added successfully");

            idField.setText("");
            titleField.setText("");
            detailField.setText("");
        }
        catch (IllegalArgumentException ex)
        {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Invalid Input", JOptionPane.ERROR_MESSAGE);
        }
        catch (DataAccessException ex)
        {
            showDatabaseError(ex);
        }
    }

    private void onBorrow()
    {
        int row = itemTable.getSelectedRow();

        if (row == -1)
        {
            showInformation("Please select an item");
            return;
        }

        if (memberCombo.getSelectedItem() == null)
        {
            showInformation("No members available");
            return;
        }

        String itemId = tableModel.getValueAt(row, 0).toString();
        String memberId = memberCombo.getSelectedItem().toString().split(" - ")[0];

        try
        {
            controller.borrow(itemId, memberId);
            statusLabel.setText(itemId + " borrowed by " + memberId);
        }
        catch (ItemNotAvailableException | MemberNotFoundException ex)
        {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Borrow Error", JOptionPane.WARNING_MESSAGE);
        }
        catch (DataAccessException ex)
        {
            showDatabaseError(ex);
        }
        finally
        {
            refreshTable();
        }
    }

    private void onReturn()
    {
        int row = itemTable.getSelectedRow();

        if (row == -1)
        {
            showInformation("Please select an item");
            return;
        }

        String itemId = tableModel.getValueAt(row, 0).toString();

        try
        {
            controller.giveBack(itemId);
            statusLabel.setText(itemId + " returned successfully");
        }
        catch (ItemNotAvailableException ex)
        {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Return Error", JOptionPane.WARNING_MESSAGE);
        }
        catch (DataAccessException ex)
        {
            showDatabaseError(ex);
        }
        finally
        {
            refreshTable();
        }
    }

    private void onSearch()
    {
        List<LibraryItem> results = controller.search(searchField.getText().trim());

        refreshTable(results);
        statusLabel.setText(results.size() + " item(s) found");
    }

    private void onLoanReport()
    {
        JOptionPane.showMessageDialog(this, controller.loanReport(),
                "Loan Report", JOptionPane.INFORMATION_MESSAGE);
    }

    private void onTopMembers()
    {
        StringBuilder message = new StringBuilder("TOP ACTIVE MEMBERS\n\n");

        for (Member member : controller.getTopActiveMembers())
        {
            message.append(member.getName())
                    .append(" - ")
                    .append(member.getBorrowedCount())
                    .append(" borrowed item(s)\n");
        }

        JOptionPane.showMessageDialog(this, message.toString(),
                "Top Active Members", JOptionPane.INFORMATION_MESSAGE);
    }

    private void refreshMembers()
    {
        memberCombo.removeAllItems();

        for (Member member : controller.getMembers())
        {
            memberCombo.addItem(member.getMemberId() + " - " + member.getName());
        }
    }

    private void refreshTable()
    {
        refreshTable(controller.getItems());
    }

    private void refreshTable(List<LibraryItem> items)
    {
        tableModel.setRowCount(0);

        for (LibraryItem item : items)
        {
            String status = item.getBorrower() != null
                    ? "On loan: " + item.getBorrower().getName()
                    : "Available";

            tableModel.addRow(new Object[]{
                    item.getId(),
                    item.getTitle(),
                    item.getClass().getSimpleName(),
                    detailOf(item),
                    status
            });
        }
    }

    private String detailOf(LibraryItem item)
    {
        if (item instanceof Book book)
        {
            return book.getAuthor();
        }
        if (item instanceof DVD dvd)
        {
            return dvd.getDurationMinutes() + " min";
        }
        if (item instanceof Magazine magazine)
        {
            return "Issue " + magazine.getIssueNumber();
        }
        return "";
    }

    private void onNewMember()
    {
        JComboBox<String> type = new JComboBox<>(new String[]{"Student", "Staff"});
        JTextField id = new JTextField();
        JTextField name = new JTextField();

        JPanel form = new JPanel(new GridLayout(0, 2, 6, 8));
        form.add(new JLabel("Type:"));
        form.add(type);
        form.add(new JLabel("ID:"));
        form.add(id);
        form.add(new JLabel("Name:"));
        form.add(name);

        int answer = JOptionPane.showConfirmDialog(
                this, form, "New Member", JOptionPane.OK_CANCEL_OPTION);

        if (answer != JOptionPane.OK_OPTION)
        {
            return;
        }

        try
        {
            controller.addMember((String) type.getSelectedItem(), id.getText(), name.getText());
            refreshMembers();
            statusLabel.setText("Member added successfully");
        }
        catch (IllegalArgumentException ex)
        {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Invalid Input", JOptionPane.ERROR_MESSAGE);
        }
        catch (DataAccessException ex)
        {
            showDatabaseError(ex);
        }
    }

    private void onHistory()
    {
        try
        {
            DefaultTableModel model = new DefaultTableModel(
                    new String[]{"Borrowed at", "Item", "Member", "Returned at"}, 0);

            controller.loanHistory().forEach(model::addRow);

            JScrollPane pane = new JScrollPane(new JTable(model));
            pane.setPreferredSize(new Dimension(600, 200));

            JOptionPane.showMessageDialog(this, pane,
                    "Loan History", JOptionPane.PLAIN_MESSAGE);
        }
        catch (DataAccessException ex)
        {
            showDatabaseError(ex);
        }
    }

    private void showInformation(String message)
    {
        JOptionPane.showMessageDialog(this, message,
                "Information", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showDatabaseError(DataAccessException ex)
    {
        JOptionPane.showMessageDialog(this, ex.getMessage(),
                "Database Error", JOptionPane.ERROR_MESSAGE);
    }
    private final ExecutorService overdueExecutor =
            Executors.newSingleThreadExecutor(r -> {
                Thread thread = new Thread(r, "overdue-checker");
                thread.setDaemon(true);
                return thread;
            });


}
