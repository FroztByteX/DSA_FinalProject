package circa.view;

import circa.controller.StudentController;
import circa.model.Book;
import circa.model.BorrowRecord;
import circa.model.Student;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.LocalDate;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.table.DefaultTableModel;

public class MyBorrowedPanel extends RefreshablePanel {
    private final Student student;
    private final StudentController controller;
    private final DefaultTableModel borrowedModel =
            Widgets.readOnlyModel("Book Title", "Borrow Date", "Due Date", "Return Status");
    private final JTable borrowedTable = new JTable(borrowedModel);
    private final JPanel coverHolder = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
    private final JLabel detailTitle = new JLabel();
    private final JTextArea detailText = new JTextArea();
    private BorrowRecord[] borrowedRows = new BorrowRecord[0];

    public MyBorrowedPanel(Student student, StudentController controller) {
        this.student = student;
        this.controller = controller;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        Widgets.sortable(borrowedTable);

        JButton returnButton = new JButton("Return Book");
        returnButton.addActionListener(e -> returnSelected());
        JPanel borrowed = new JPanel(new BorderLayout());
        borrowed.setBorder(BorderFactory.createTitledBorder("My Borrowed Books"));
        borrowed.add(new JScrollPane(borrowedTable), BorderLayout.CENTER);
        borrowed.add(returnButton, BorderLayout.SOUTH);

        coverHolder.setOpaque(false);
        coverHolder.setBorder(BorderFactory.createEmptyBorder(6, 0, 8, 0));
        detailTitle.setFont(detailTitle.getFont().deriveFont(Font.BOLD, 16f));
        detailTitle.setBorder(BorderFactory.createEmptyBorder(0, 4, 6, 4));
        detailText.setEditable(false);
        detailText.setLineWrap(true);
        detailText.setWrapStyleWord(true);
        detailText.setOpaque(false);
        detailText.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 4));
        JScrollPane detailScroll = new JScrollPane(detailText);
        detailScroll.setBorder(BorderFactory.createEmptyBorder());
        detailScroll.setOpaque(false);
        detailScroll.getViewport().setOpaque(false);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(coverHolder, BorderLayout.NORTH);
        header.add(detailTitle, BorderLayout.CENTER);

        JPanel details = new JPanel(new BorderLayout());
        details.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createTitledBorder("Book Details"),
                BorderFactory.createEmptyBorder(4, 8, 8, 8)));
        details.setPreferredSize(new Dimension(340, 0));
        details.add(header, BorderLayout.NORTH);
        details.add(detailScroll, BorderLayout.CENTER);

        add(borrowed, BorderLayout.CENTER);
        add(details, BorderLayout.EAST);

        borrowedTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showSelected();
            }
        });
        showSelected();
    }

    private void returnSelected() {
        int row = borrowedTable.getSelectedRow();
        if (row < 0) {
            Messages.info(this, "Select a borrowed book first.");
            return;
        }
        Messages.show(this, controller.returnBook(borrowedRows[borrowedTable.convertRowIndexToModel(row)].getId()));
        refresh();
    }

    private void showSelected() {
        coverHolder.removeAll();
        int row = borrowedTable.getSelectedRow();
        if (row < 0 || row >= borrowedTable.getRowCount()) {
            detailTitle.setText(borrowedRows.length == 0 ? "No borrowed books yet" : "Select a book");
            detailText.setText(borrowedRows.length == 0
                    ? "Borrow a book from the catalog and its cover and details will appear here."
                    : "Click a book in the list to see its cover and details.");
            coverHolder.revalidate();
            coverHolder.repaint();
            return;
        }
        BorrowRecord record = borrowedRows[borrowedTable.convertRowIndexToModel(row)];
        Book book = record.getBook();
        coverHolder.add(Widgets.cover(book.getCoverPath(), 190, 260));
        detailTitle.setText(book.getTitle());
        LocalDate today = LocalDate.now();
        detailText.setText("Author: " + book.getAuthor()
                + "\nCategory: " + book.getCategory()
                + "\nBook ID: " + book.getId()
                + "\nISBN: " + dash(book.getIsbn())
                + "\nReleased: " + (book.getReleaseDate() == null ? "-" : Formats.date(book.getReleaseDate()))
                + "\nPublisher: " + dash(book.getPublisher())
                + "\nLanguage: " + dash(book.getLanguage())
                + "\nPages: " + dash(book.getPages())
                + "\n\nBorrowed: " + Formats.date(record.getBorrowDate())
                + "\nDue: " + Formats.date(record.getDueDate())
                + "\nStatus: " + record.getStatus(today)
                + "\n\nSynopsis:\n" + dash(book.getSynopsis()));
        detailText.setCaretPosition(0);
        coverHolder.revalidate();
        coverHolder.repaint();
    }

    private static String dash(String value) {
        return value == null || value.isEmpty() ? "-" : value;
    }

    @Override
    public void refresh() {
        LocalDate today = LocalDate.now();
        borrowedRows = controller.activeLoans(student);
        borrowedModel.setRowCount(0);
        for (BorrowRecord record : borrowedRows) {
            borrowedModel.addRow(new Object[]{record.getBook().getTitle(), Formats.date(record.getBorrowDate()),
                    Formats.date(record.getDueDate()), record.getStatus(today)});
        }
        if (borrowedRows.length > 0) {
            borrowedTable.setRowSelectionInterval(0, 0);
        } else {
            borrowedTable.clearSelection();
        }
        showSelected();
    }
}
