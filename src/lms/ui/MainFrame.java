package lms.ui;

import lms.Exception.ItemNotAvailableException;
import lms.Exception.MemberNotFoundException;
import lms.model.*;
import lms.service.LibraryController;
import lms.service.OverdueChecker;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class MainFrame extends JFrame {
    private final LibraryController controller;
    private final DefaultTableModel tableModel;
    private final JTable table;

    private final JTextField searchField = new JTextField(18);
    private final JButton searchButton = new JButton("Search");

    private final JTextField idField = new JTextField(12);
    private final JTextField titleField = new JTextField(12);
    private final JTextField detailField = new JTextField(12);
    private final JComboBox<String> typeBox = new JComboBox<>(new String[]{"Book", "DVD", "Magazine"});
    private final JComboBox<String> memberBox = new JComboBox<>();

    private final JButton addButton = new JButton("Add Item");
    private final JButton borrowButton = new JButton("Borrow");
    private final JButton returnButton = new JButton("Return");
    private final JButton reportButton = new JButton("Loan Report");
    private final JButton importButton = new JButton("Import Sample Books");

    private final JProgressBar importProgress = new JProgressBar(0, 100);
    private final JLabel overdueLabel = new JLabel("Overdue (>0 days): 0");
    private final JLabel statusLabel = new JLabel(" Ready");

    public MainFrame(LibraryController controller) {
        super("Library Management System");
        this.controller = controller;

        String[] columns = {"ID", "Title", "Type", "Detail", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setRowHeight(24);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(1).setPreferredWidth(200);
        table.getColumnModel().getColumn(3).setPreferredWidth(140);
        table.getColumnModel().getColumn(4).setPreferredWidth(190);

        JPanel form = new JPanel(new GridLayout(0, 2, 6, 8));
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("New item"),
                BorderFactory.createEmptyBorder(0, 0, 8, 0)
        ));
        form.add(new JLabel("Type:"));
        form.add(typeBox);
        form.add(new JLabel("ID:"));
        form.add(idField);
        form.add(new JLabel("Title:"));
        form.add(titleField);
        form.add(new JLabel("Detail:"));
        form.add(detailField);
        form.add(new JLabel(""));
        form.add(addButton);

        importProgress.setStringPainted(true);
        importProgress.setValue(0);

        JPanel west = new JPanel(new BorderLayout(0, 8));
        west.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 4));
        west.add(form, BorderLayout.NORTH);

        JPanel westBottom = new JPanel(new GridLayout(0, 1, 6, 6));
        westBottom.add(importButton);
        westBottom.add(importProgress);
        west.add(westBottom, BorderLayout.SOUTH);

        JLabel heading = new JLabel("Library Management System", SwingConstants.CENTER);
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 20f));
        heading.setBorder(BorderFactory.createEmptyBorder(10, 0, 6, 0));

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 4));
        searchBar.add(new JLabel("Search:"));
        searchBar.add(searchField);
        searchBar.add(searchButton);

        JPanel north = new JPanel(new BorderLayout());
        north.add(heading, BorderLayout.NORTH);
        north.add(searchBar, BorderLayout.SOUTH);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        buttons.add(new JLabel("Member:"));
        buttons.add(memberBox);
        buttons.add(borrowButton);
        buttons.add(returnButton);
        buttons.add(reportButton);

        JPanel southLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        southLeft.add(statusLabel);
        southLeft.add(overdueLabel);

        JPanel south = new JPanel(new BorderLayout());
        south.add(southLeft, BorderLayout.WEST);
        south.add(buttons, BorderLayout.EAST);

        setLayout(new BorderLayout());
        add(north, BorderLayout.NORTH);
        add(west, BorderLayout.WEST);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);

        wireEvents();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(980, 500);
        setLocationRelativeTo(null);

        loadMembers();
        refreshTable(controller.getItems());

        OverdueChecker.start(controller, 3000L, count ->
                SwingUtilities.invokeLater(() -> overdueLabel.setText("Overdue (>0 days): " + count))
        );
    }

    private void wireEvents() {
        addButton.addActionListener(e -> onAdd());
        borrowButton.addActionListener(e -> onBorrow());
        returnButton.addActionListener(e -> onReturn());
        searchButton.addActionListener(e -> onSearch());
        searchField.addActionListener(e -> onSearch());
        reportButton.addActionListener(e -> onReport());
        importButton.addActionListener(e -> onImport());
    }

    private void onImport() {
        importButton.setEnabled(false);
        importProgress.setValue(0);
        importProgress.setString("Importing...");
        setStatus("Importing sample books...");

        ImportWorker worker = new ImportWorker(controller, importProgress, () -> {
            importButton.setEnabled(true);
            refreshTable(controller.search(searchField.getText()));
            setStatus("Import finished");
        });
        worker.execute();
    }

    private void onSearch() {
        List<LibraryItem> results = controller.search(searchField.getText());
        refreshTable(results);
        setStatus("Showing " + results.size() + " item(s)");
    }

    private void onReport() {
        JOptionPane.showMessageDialog(
                this,
                controller.loanReport(),
                "Loan Report",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void onAdd() {
        try {
            controller.addItem(
                    (String) typeBox.getSelectedItem(),
                    idField.getText().trim(),
                    titleField.getText(),
                    detailField.getText()
            );
            setStatus("Added " + titleField.getText().trim());
            idField.setText("");
            titleField.setText("");
            detailField.setText("");
            refreshTable(controller.search(searchField.getText()));
        } catch (IllegalArgumentException ex) {
            showError("Cannot add item", ex.getMessage());
        }
    }

    private void onBorrow() {
        String itemId = selectedItemId();
        if (itemId == null) return;
        String memberId = ((String) memberBox.getSelectedItem()).split(" - ")[0];
        try {
            controller.borrow(itemId, memberId);
            setStatus(itemId + " borrowed by " + memberId);
            refreshTable(controller.search(searchField.getText()));
        } catch (ItemNotAvailableException ex) {
            showError("Cannot borrow", ex.getMessage());
        } catch (MemberNotFoundException ex) {
            showError("Unknown member", ex.getMessage());
        }
    }

    private void onReturn() {
        String itemId = selectedItemId();
        if (itemId == null) return;
        try {
            controller.giveBack(itemId);
            setStatus(itemId + " returned");
            refreshTable(controller.search(searchField.getText()));
        } catch (ItemNotAvailableException ex) {
            showError("Cannot return", ex.getMessage());
        }
    }

    private String selectedItemId() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Select a row in the table first.",
                    "Nothing selected",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return null;
        }
        return (String) tableModel.getValueAt(row, 0);
    }

    private void showError(String title, String message) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.WARNING_MESSAGE);
        setStatus(title + ": " + message);
    }

    private void setStatus(String text) {
        statusLabel.setText(" " + text);
    }

    private void loadMembers() {
        memberBox.removeAllItems();
        for (Member m : controller.getMembers()) {
            memberBox.addItem(m.getMemberId() + " - " + m.getName());
        }
    }

    private void refreshTable(List<LibraryItem> items) {
        tableModel.setRowCount(0);
        for (LibraryItem item : items) {
            tableModel.addRow(new Object[]{
                    item.getId(),
                    item.getTitle(),
                    item.getClass().getSimpleName(),
                    detailOf(item),
                    item.isBorrowed() ? "On loan: " + item.getBorrowedBy().getName() : "Available"
            });
        }
    }

    private String detailOf(LibraryItem item) {
        if (item instanceof Book b) return b.getAuthor();
        if (item instanceof DVD d) return d.getDurationMinutes() + " min";
        if (item instanceof Magazine m) return "Issue " + m.getIssueNumber();
        return "";
    }
}