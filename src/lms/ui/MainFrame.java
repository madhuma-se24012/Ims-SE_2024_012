package lms.ui;

import lms.model.Book;
import lms.model.DVD;
import lms.model.Magazine;
import lms.model.LibraryItem;
import lms.model.Member;

import lms.service.LibraryController;
import lms.exception.ItemNotAvailableException;
import lms.exception.MemberNotFoundException;
import lms.exception.DataAccessException;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;

import java.util.List;

public class MainFrame extends JFrame
{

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

    public MainFrame(LibraryController controller)
    {

        this.controller = controller;


        setTitle("Library Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 600);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout(5, 5));


        JLabel heading = new JLabel(
                "Library Management System",
                SwingConstants.CENTER);

        heading.setFont(new Font("Arial", Font.BOLD, 20));

        searchField = new JTextField(22);

        JButton searchButton = new JButton("Search");

        JPanel searchPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER));

        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);

        JPanel topPanel = new JPanel(new BorderLayout());

        topPanel.add(heading, BorderLayout.NORTH);
        topPanel.add(searchPanel, BorderLayout.SOUTH);

        String[] columns = {
                "ID", "Title", "Type", "Detail", "Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        itemTable = new JTable(tableModel);

        itemTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        JScrollPane tableScrollPane =
                new JScrollPane(itemTable);


        JPanel centerPanel = new JPanel(
                new BorderLayout(5, 5));

        centerPanel.add(topPanel, BorderLayout.NORTH);
        centerPanel.add(tableScrollPane, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);

        JPanel formPanel = new JPanel(
                new GridLayout(0, 2, 6, 8));

        formPanel.setBorder(
                new TitledBorder("Add Library Item"));

        typeCombo = new JComboBox<>(
                new String[]{"Book", "DVD", "Magazine"});

        idField = new JTextField();
        titleField = new JTextField();
        detailField = new JTextField();

        formPanel.add(new JLabel("Type:"));
        formPanel.add(typeCombo);

        formPanel.add(new JLabel("ID:"));
        formPanel.add(idField);

        formPanel.add(new JLabel("Title:"));
        formPanel.add(titleField);

        formPanel.add(new JLabel("Detail:"));
        formPanel.add(detailField);

        JButton addButton = new JButton("Add Item");

        formPanel.add(new JLabel(""));
        formPanel.add(addButton);

        JPanel westPanel = new JPanel(
                new BorderLayout());

        westPanel.add(formPanel, BorderLayout.NORTH);

        westPanel.setPreferredSize(
                new java.awt.Dimension(220, 0));

        JPanel libraryPanel = new JPanel(new GridLayout(0, 1, 0, 5));
        libraryPanel.setBorder(new TitledBorder("Library"));

        JButton memberButton = new JButton("New Member...");
        JButton reportButton = new JButton("Loan Report");
        JButton historyButton = new JButton("Loan History");

        memberButton.addActionListener(e -> onNewMember());
        historyButton.addActionListener(e -> onHistory());

        libraryPanel.add(memberButton);
        libraryPanel.add(reportButton);
        libraryPanel.add(historyButton);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.add(libraryPanel, BorderLayout.NORTH);
        westPanel.add(wrapper, BorderLayout.CENTER);


        add(westPanel, BorderLayout.WEST);

        JPanel southPanel = new JPanel(
                new BorderLayout());

        statusLabel = new JLabel("Ready");

        JPanel actionPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 6, 5));

        memberCombo = new JComboBox<>();

        JButton borrowButton = new JButton("Borrow");

        JButton returnButton = new JButton("Return");

        JButton topButton = new JButton("Top Active Members");
        actionPanel.add(topButton);
        topButton.addActionListener(e -> onTopMembers());

        actionPanel.add(new JLabel("Member:"));

        actionPanel.add(memberCombo);

        actionPanel.add(borrowButton);
        actionPanel.add(returnButton);


        southPanel.add(statusLabel, BorderLayout.WEST);
        southPanel.add(actionPanel, BorderLayout.EAST);

        add(southPanel, BorderLayout.SOUTH);

        addButton.addActionListener(
                e -> onAdd());

        borrowButton.addActionListener(
                e -> onBorrow());

        returnButton.addActionListener(
                e -> onReturn());
        reportButton.addActionListener(
                e -> onLoanReport());

        searchButton.addActionListener(
                e -> onSearch());

        searchField.addActionListener(
                e -> onSearch());

        refreshMembers();
        refreshTable();
    }


    private void onAdd()
    {
        String type =
                (String) typeCombo.getSelectedItem();

        try
        {
            controller.addItem(
                    type,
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

            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Invalid Input",
                    JOptionPane.ERROR_MESSAGE
            );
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

            JOptionPane.showMessageDialog(
                    this, "Please select an item", "Information",
                    JOptionPane.INFORMATION_MESSAGE);

            return;
        }

        if (memberCombo.getSelectedItem() == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "No members available",
                    "Information",
                    JOptionPane.INFORMATION_MESSAGE);

            return;
        }

        String itemId =
                tableModel.getValueAt(row, 0).toString();

        String memberText =
                memberCombo.getSelectedItem().toString();

        String memberId =
                memberText.split(" - ")[0];

        try
        {

            controller.borrow(itemId, memberId);

            statusLabel.setText(
                    itemId + " borrowed by " + memberId
            );

        }
        catch (ItemNotAvailableException |
               MemberNotFoundException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Borrow Error",
                    JOptionPane.WARNING_MESSAGE);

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

            JOptionPane.showMessageDialog(
                    this,
                    "Please select an item",
                    "Information",
                    JOptionPane.INFORMATION_MESSAGE);

            return;
        }

        String itemId =
                tableModel.getValueAt(row, 0).toString();

        try
        {

            controller.giveBack(itemId);

            statusLabel.setText(itemId + " returned successfully");

        }
        catch (ItemNotAvailableException ex)
        {

            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Return Error",
                    JOptionPane.WARNING_MESSAGE);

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

        String keyword = searchField.getText().trim();

        List<LibraryItem> results = controller.search(keyword);

        refreshTable(results);

        statusLabel.setText(results.size() + " item(s) found");
    }


    private void onLoanReport()
    {
        JOptionPane.showMessageDialog(
                this,
                controller.loanReport(),
                "Loan Report",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void onTopMembers()
    {

        List<Member> topMembers = controller.getTopActiveMembers();

        StringBuilder message = new StringBuilder();

        message.append("TOP ACTIVE MEMBERS\n\n");

        for (Member member : topMembers)
        {

            message.append(member.getName())
                    .append(" - ")
                    .append(member.getBorrowedCount())
                    .append(" borrowed item(s)\n");
        }

        JOptionPane.showMessageDialog(
                this,
                message.toString(),
                "Top Active Members",
                JOptionPane.INFORMATION_MESSAGE);
    }


    private void refreshMembers()
    {

        memberCombo.removeAllItems();

        for (Member member : controller.getMembers())
        {

            memberCombo.addItem(
                    member.getMemberId()
                            + " - "
                            + member.getName());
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

            String type =
                    item.getClass().getSimpleName();

            String detail = "";

            if (item instanceof Book)
            {

                detail = ((Book) item).getAuthor();

            }
            else if (item instanceof DVD)
            {

                detail =
                        ((DVD) item).getDurationMinutes()
                                + " min";

            }
            else if (item instanceof Magazine)
            {

                detail =
                        "Issue "
                                + ((Magazine) item).getIssueNumber();
            }

            String status;

            if (item.getBorrower() != null)
            {

                status = "On loan: " + item.getBorrower().getName();

            }
            else
            {

                status = "Available";
            }

            tableModel.addRow(new Object[]{
                    item.getId(),
                    item.getTitle(),
                    type,
                    detail,
                    status
            });


        }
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
            pane.setPreferredSize(new java.awt.Dimension(600, 200));

            JOptionPane.showMessageDialog(this, pane,
                    "Loan History", JOptionPane.PLAIN_MESSAGE);
        }
        catch (DataAccessException ex)
        {
            showDatabaseError(ex);
        }
    }

    private void showDatabaseError(DataAccessException ex)
    {
        JOptionPane.showMessageDialog(this, ex.getMessage(),
                "Database Error", JOptionPane.ERROR_MESSAGE);
    }

}
