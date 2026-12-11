package lms.ui;

import lms.model.Book;
import lms.model.DVD;
import lms.model.Magazine;
import lms.model.LibraryItem;
import lms.service.Library;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class MainFrame extends JFrame {

    private final Library library;

    private final DefaultTableModel tableModel;
    private final JTable itemTable;

    private final JComboBox<String> typeCombo;
    private final JTextField idField;
    private final JTextField titleField;
    private final JTextField detailField;

    private final JLabel statusLabel;

    public MainFrame(Library library) {

        this.library = library;

        setTitle("Library Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(820, 460);
        setLocationRelativeTo(null);

        JLabel heading = new JLabel("Library Management System", SwingConstants.CENTER);

        heading.setFont(new Font("Arial", Font.BOLD, 20));
        add(heading, BorderLayout.NORTH);

        String[] columns =
                {
                "ID", "Title", "Type", "Detail", "Status"
                };

        tableModel = new DefaultTableModel(columns, 0)
        {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        itemTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(itemTable);

        add(scrollPane, BorderLayout.CENTER);

        JPanel formPanel = new JPanel(new GridLayout(0, 2, 6, 8));

        formPanel.setBorder
                (new TitledBorder("Add Library Item"));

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

        // SOUTH: Status and buttons
        JPanel southPanel = new JPanel(
                new BorderLayout()
        );

        statusLabel = new JLabel("Ready");

        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );

        JButton borrowButton = new JButton("Borrow");
        JButton returnButton = new JButton("Return");

        buttonPanel.add(borrowButton);
        buttonPanel.add(returnButton);

        southPanel.add(statusLabel, BorderLayout.WEST);
        southPanel.add(buttonPanel, BorderLayout.EAST);

        add(southPanel, BorderLayout.SOUTH);

        refreshTable();

    }

    private void refreshTable()
    {

        tableModel.setRowCount(0);

        for (LibraryItem item : library.getItems())
        {

            String type = item.getClass().getSimpleName();
            String detail = "";

            if (item instanceof Book)
            {
                detail = ((Book) item).getAuthor();

            } else if (item instanceof DVD)
            {
                detail = ((DVD) item).getDurationMinutes()
                        + " min";

            } else if (item instanceof Magazine)
            {
                detail = "Issue "
                        + ((Magazine) item).getIssueNumber();
            }

            String status = item.isBorrowed()
                    ? "Borrowed"
                    : "Available";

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
