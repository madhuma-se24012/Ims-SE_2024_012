
package lms.ui;

import lms.model.Book;
import lms.model.DVD;
import lms.model.Magazine;
import lms.model.LibraryItem;
import lms.model.Member;
import lms.service.LibraryController;
import lms.exception.ItemNotAvailableException;
import lms.exception.MemberNotFoundException;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class MainFrame extends JFrame {

    private final LibraryController controller;

    private final DefaultTableModel tableModel;
    private final JTable itemTable;

    private final JComboBox<String> typeCombo;
    private final JComboBox<String> memberCombo;

    private final JTextField idField;
    private final JTextField titleField;
    private final JTextField detailField;

    private final JLabel statusLabel;

    public MainFrame(LibraryController controller) {

        this.controller = controller;

        setTitle("Library Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 500);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JLabel heading = new JLabel("Library Management System",
                SwingConstants.CENTER);

        heading.setFont(new Font("Arial", Font.BOLD, 20));

        add(heading, BorderLayout.NORTH);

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
        itemTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        add(new JScrollPane(itemTable), BorderLayout.CENTER);


        JPanel formPanel = new JPanel(new GridLayout(0, 2, 6, 8));
        formPanel.setBorder(new TitledBorder("Add Library Item"));

        typeCombo = new JComboBox<>(
                new String[]{"Book", "DVD", "Magazine"}
        );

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

        JPanel westPanel = new JPanel(new BorderLayout());
        westPanel.add(formPanel, BorderLayout.NORTH);

        add(westPanel, BorderLayout.WEST);

        JPanel southPanel = new JPanel(new BorderLayout());

        statusLabel = new JLabel("Ready");

        JPanel actionPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT));

        memberCombo = new JComboBox<>();

        JButton borrowButton = new JButton("Borrow");
        JButton returnButton = new JButton("Return");

        actionPanel.add(new JLabel("Member:"));
        actionPanel.add(memberCombo);
        actionPanel.add(borrowButton);
        actionPanel.add(returnButton);

        southPanel.add(statusLabel, BorderLayout.WEST);
        southPanel.add(actionPanel, BorderLayout.EAST);
        add(southPanel, BorderLayout.SOUTH);
        addButton.addActionListener(e -> onAdd());
        borrowButton.addActionListener(e -> onBorrow());
        returnButton.addActionListener(e -> onReturn());

        refreshMembers();
        refreshTable();
    }
    private void onAdd() {

        String type = (String) typeCombo.getSelectedItem();

        try {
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
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onBorrow()
    {

        int row = itemTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select an item",
                    "Information",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        if (memberCombo.getSelectedItem() == null)
        {
            JOptionPane.showMessageDialog(
                    this,
                    "No members available",
                    "Information",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String itemId = tableModel.getValueAt(row, 0).toString();

        String memberText =
                memberCombo.getSelectedItem().toString();

        String memberId = memberText.split(" - ")[0];

        try {

            controller.borrow(itemId, memberId);

            statusLabel.setText(
                    itemId + " borrowed by " + memberId
            );

        }
        catch (ItemNotAvailableException |
                 MemberNotFoundException ex)
        {

            JOptionPane.showMessageDialog(
                   this,
                    ex.getMessage(),
                    "Borrow Error",
                    JOptionPane.WARNING_MESSAGE
            );
        }
        finally
        {
            refreshTable();
        }
    }

    private void onReturn() {

        int row = itemTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select an item",
                    "Information",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        String itemId = tableModel.getValueAt(row, 0).toString();

        try {

            controller.giveBack(itemId);

            statusLabel.setText(
                    itemId + " returned successfully"
            );

        } catch (ItemNotAvailableException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Return Error",
                    JOptionPane.WARNING_MESSAGE
            );

        } finally {
            refreshTable();
        }
    }

    private void refreshMembers() {

        memberCombo.removeAllItems();

        for (Member member : controller.getMembers()) {

            memberCombo.addItem(
                    member.getMemberId()
                            + " - "
                            + member.getName()
            );
        }
    }

    private void refreshTable() {

        tableModel.setRowCount(0);

        for (LibraryItem item : controller.getItems()) {

            String type = item.getClass().getSimpleName();

            String detail = "";

            if (item instanceof Book) {

                detail = ((Book) item).getAuthor();

            } else if (item instanceof DVD) {

                detail = ((DVD) item).getDurationMinutes()
                        + " min";

            } else if (item instanceof Magazine) {

                detail = "Issue "
                        + ((Magazine) item).getIssueNumber();
            }

            String status;

            if (item.getBorrower() != null) {

                status = "On loan: "
                        + item.getBorrower().getName();

            } else {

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
}
