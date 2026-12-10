package circa.view;

import circa.controller.AdminController;
import circa.model.Book;
import circa.model.BorrowRecord;
import circa.service.RecordDateField;
import circa.service.RecordSort;
import java.awt.BorderLayout;
import java.awt.Window;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.Timer;
import javax.swing.table.DefaultTableModel;

/** Book information and live status. It stays open while you work and updates every second. */
public class BookTrackerDialog extends JDialog {
    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("MM/dd/yyyy hh:mm:ss a");

    private final AdminController controller;
    private final String bookId;
    private final JTextArea info = new JTextArea(19, 60);
    private final DefaultTableModel model =
            Widgets.readOnlyModel("Student", "Borrowed", "Due", "Returned", "Status");
    private final JLabel updated = new JLabel();
    private final javax.swing.JPanel picture = new javax.swing.JPanel();
    private String shownCover;
    private final Timer timer = new Timer(1000, e -> refresh());

    public BookTrackerDialog(Window owner, AdminController controller, String bookId) {
        super(owner, "Book Tracker", ModalityType.MODELESS);
        this.controller = controller;
        this.bookId = bookId;
        info.setEditable(false);
        info.setLineWrap(true);
        info.setWrapStyleWord(true);

        JScrollPane loans = new JScrollPane(new JTable(model));
        loans.setBorder(BorderFactory.createTitledBorder("Borrowing activity"));
        loans.setPreferredSize(new java.awt.Dimension(0, 170));

        add(new JScrollPane(info), BorderLayout.NORTH);
        add(picture, BorderLayout.WEST);
        add(loans, BorderLayout.CENTER);
        add(updated, BorderLayout.SOUTH);

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                timer.stop();
            }
        });
        refresh();
        pack();
        setLocationRelativeTo(owner);
        timer.start();
    }

    private void refresh() {
        Book book = controller.findBook(bookId);
        if (book == null) {
            dispose();
            return;
        }
        StringBuilder queue = new StringBuilder();
        for (String studentId : book.getReservations()) {
            queue.append(queue.length() == 0 ? "" : ", ").append(studentId);
        }
        String text = book.getTitle() + " (" + book.getId() + ")"
                + "\nAuthor: " + book.getAuthor()
                + "\nISBN: " + book.getIsbn()
                + "\nCategory: " + book.getCategory()
                + "\nRelease date: " + Formats.date(book.getReleaseDate())
                + "\nPublisher: " + book.getPublisher()
                + "\nLanguage: " + book.getLanguage()
                + "\nPages: " + book.getPages()
                + "\nAdded to library: " + (book.getAddedAt() == null ? "-" : STAMP.format(book.getAddedAt()))
                + "\n\nSynopsis: " + book.getSynopsis()
                + "\n\nStatus: " + book.getStatus()
                + "\nAvailable: " + book.getAvailableCopies() + " of " + book.getTotalCopies()
                + "    Borrowed: " + book.getBorrowedCopies()
                + "\nReservation queue: " + (queue.length() == 0 ? "none" : queue);
        if (!text.equals(info.getText())) {
            info.setText(text);
            info.setCaretPosition(0);
        }

        if (!book.getCoverPath().equals(shownCover)) {
            shownCover = book.getCoverPath();
            picture.removeAll();
            picture.add(Widgets.cover(shownCover, 130, 170));
            picture.revalidate();
        }

        LocalDate today = LocalDate.now();
        model.setRowCount(0);
        for (BorrowRecord record : controller.allRecords(RecordSort.values()[0], RecordDateField.values()[0],
                null, null, false)) {
            if (record.getBook() == book) {
                model.addRow(new Object[]{record.getStudent().getId() + " - " + record.getStudent().getName(),
                        Formats.date(record.getBorrowDate()), Formats.date(record.getDueDate()),
                        Formats.date(record.getReturnDate()), record.getStatus(today)});
            }
        }
        updated.setText("  Live. Last updated " + STAMP.format(java.time.LocalDateTime.now()));
    }
}
