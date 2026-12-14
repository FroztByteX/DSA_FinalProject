package circa.view;

import circa.controller.StudentController;
import circa.model.Book;
import circa.model.BorrowRequest;
import circa.model.RequestStatus;
import circa.model.Student;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.LayoutManager;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

public class BorrowBooksPanel extends RefreshablePanel {
    private static final String TABLE = "table";
    private static final String EMPTY = "empty";

    private final Student student;
    private final StudentController controller;
    private final JTextField bookIdField = new JTextField(12);
    private final JLabel bookPreview = new JLabel(" ");
    private final JLabel limits = Widgets.hint(" ");
    private final DefaultTableModel model = Widgets.readOnlyModel("Book ID", "Title", "Queue Position");
    private final JTable table = new JTable(model);
    private final DefaultTableModel requestModel = Widgets.readOnlyModel(
            "Request ID", "Book", "Request Date", "Status", "Decision Date", "Librarian's Note");
    private final JTable requestTable = new JTable(requestModel);
    private final JLabel requestTitle = new JLabel("My Borrow Requests");
    private final JLabel reservationTitle = new JLabel("My Reservations");
    private final CardLayout requestCards = new CardLayout();
    private final CardLayout reservationCards = new CardLayout();
    private final JPanel requestBody = new JPanel(requestCards);
    private final JPanel reservationBody = new JPanel(reservationCards);
    private Book[] rows = new Book[0];
    private BorrowRequest[] requestRows = new BorrowRequest[0];

    public BorrowBooksPanel(Student student, StudentController controller) {
        this.student = student;
        this.controller = controller;
        setLayout(new BorderLayout(0, 12));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        Widgets.sortable(requestTable);
        Widgets.sortable(table);

        JPanel north = new JPanel(new BorderLayout());
        north.setOpaque(false);
        north.add(buildQuickAction(), BorderLayout.NORTH);

        JPanel sections = new JPanel(new GridBagLayout());
        sections.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.fill = GridBagConstraints.BOTH;
        c.weightx = 1;
        c.weighty = 3;
        c.insets = new Insets(0, 0, 12, 0);
        sections.add(buildSection(requestTitle,
                "Requests you sent to the librarian. Click a column heading to sort.",
                requestTable, requestBody, requestCards, "Cancel Selected Request", true,
                "You have not sent any borrow requests yet. Enter a Book ID above or use the Book Catalog."), c);
        c.weighty = 2;
        c.insets = new Insets(0, 0, 0, 0);
        sections.add(buildSection(reservationTitle,
                "Books you are queued for. You are notified when a copy is free.",
                table, reservationBody, reservationCards, "Cancel Selected Reservation", false,
                "No reservations. Reserve a book that has no copies available and it will be listed here."), c);

        add(north, BorderLayout.NORTH);
        add(sections, BorderLayout.CENTER);
    }

    private JPanel buildQuickAction() {
        JButton borrow = new JButton("Request to Borrow");
        JButton reserve = new JButton("Reserve");

        JLabel heading = new JLabel("Borrow or reserve a book");
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 16f));
        Theme.tint(heading, null, Theme.Role.HEADING);
        JLabel steps = Widgets.hint("Type the Book ID (shown in the catalog). The book is checked as you type.");

        JPanel titles = new JPanel(new GridLayout(0, 1, 0, 2));
        titles.setOpaque(false);
        titles.add(heading);
        titles.add(steps);

        JPanel entry = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        entry.setOpaque(false);
        entry.add(new JLabel("Book ID"));
        entry.add(bookIdField);
        entry.add(borrow);
        entry.add(reserve);
        bookPreview.setFont(bookPreview.getFont().deriveFont(Font.BOLD, 13f));
        entry.add(bookPreview);


        JPanel body = new JPanel(new BorderLayout(0, 8));
        body.setOpaque(false);
        body.add(titles, BorderLayout.NORTH);
        body.add(entry, BorderLayout.CENTER);
        body.add(limits, BorderLayout.SOUTH);
        Card card = new Card(new BorderLayout());
        card.add(body, BorderLayout.CENTER);

        bookIdField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                updatePreview();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                updatePreview();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                updatePreview();
            }
        });
        borrow.addActionListener(e -> {
            requestBorrow();
            refresh();
        });
        reserve.addActionListener(e -> {
            Messages.show(this, controller.reserve(student, bookIdField.getText()));
            refresh();
        });
        return card;
    }

    private JPanel buildSection(JLabel title, String subtitle, JTable content, JPanel body, CardLayout cards,
                                String cancelText, boolean forRequests, String emptyText) {
        title.setFont(title.getFont().deriveFont(Font.BOLD, 15f));
        Theme.tint(title, null, Theme.Role.HEADING);
        JPanel titles = new JPanel(new GridLayout(0, 1, 0, 2));
        titles.setOpaque(false);
        titles.add(title);
        titles.add(Widgets.hint(subtitle));

        JLabel empty = new JLabel(emptyText, SwingConstants.CENTER);
        Theme.tint(empty, null, Theme.Role.MUTED);
        body.setOpaque(false);
        body.add(new JScrollPane(content), TABLE);
        body.add(empty, EMPTY);

        JButton cancel = new JButton(cancelText);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        actions.setOpaque(false);
        actions.add(cancel);

        Card card = new Card(new BorderLayout(0, 10));
        card.add(titles, BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);
        card.add(actions, BorderLayout.SOUTH);

        cancel.addActionListener(e -> {
            int row = content.getSelectedRow();
            if (row < 0) {
                Messages.info(this, forRequests ? "Select a borrow request first." : "Select a reservation first.");
                return;
            }
            int index = content.convertRowIndexToModel(row);
            if (forRequests) {
                Messages.show(this, controller.cancelBorrowRequest(student, requestRows[index].getId()));
            } else {
                Messages.show(this, controller.cancelReservation(student, rows[index].getId()));
            }
            refresh();
        });
        return card;
    }

    private void updatePreview() {
        String id = bookIdField.getText().trim();
        if (id.isEmpty()) {
            bookPreview.setText(" ");
            return;
        }
        Book book = null;
        try {
            book = controller.findBook(id);
        } catch (RuntimeException ignored) {
            // an unknown id is shown as "not found"
        }
        if (book == null) {
            bookPreview.setForeground(Theme.ALERT);
            bookPreview.setText("No book found with that ID");
        } else {
            bookPreview.setForeground(book.isAvailable() ? new Color(0x2E9E5B) : Theme.AMBER);
            bookPreview.setText(book.getTitle() + "  -  " + (book.isAvailable()
                    ? "Available (" + book.getAvailableCopies() + "/" + book.getTotalCopies() + ")"
                    : "No copies left - you can reserve it"));
        }
    }

    private void requestBorrow() {
        String problem = controller.borrowRequestProblem(student, bookIdField.getText());
        if (problem != null) {
            Messages.info(this, problem);
            return;
        }
        BorrowRequestDialog.open(this, student, controller, controller.findBook(bookIdField.getText()));
    }

    @Override
    public void refresh() {
        requestRows = controller.myBorrowRequests(student);
        requestModel.setRowCount(0);
        int pending = 0;
        for (BorrowRequest request : requestRows) {
            requestModel.addRow(new Object[]{request.getId(), request.getBook().getTitle(),
                    Formats.date(request.getRequestDate()), request.getStatus(),
                    Formats.date(request.getDecisionDate()), request.getDecisionNote()});
            if (request.getStatus() == RequestStatus.PENDING) {
                pending++;
            }
        }
        rows = controller.pendingReservations(student);
        model.setRowCount(0);
        for (Book book : rows) {
            model.addRow(new Object[]{book.getId(), book.getTitle(), controller.queuePosition(student, book)});
        }
        requestTitle.setText("My Borrow Requests (" + requestRows.length + ")");
        reservationTitle.setText("My Reservations (" + rows.length + ")");
        requestCards.show(requestBody, requestRows.length == 0 ? EMPTY : TABLE);
        reservationCards.show(reservationBody, rows.length == 0 ? EMPTY : TABLE);
        limits.setText("You have " + controller.activeLoans(student).length + " of " + controller.maxActiveLoans()
                + " books borrowed, " + pending + " request" + (pending == 1 ? "" : "s") + " pending, "
                + rows.length + " of " + controller.maxReservations() + " reservations used. Loans last "
                + controller.loanDays() + " days, and you can't borrow while a book is overdue.");
    }

    /** White rounded-looking panel that follows the light/dark theme. */
    private static final class Card extends JPanel implements Themed {
        private Card(LayoutManager layout) {
            super(layout);
            applyTheme();
        }

        @Override
        public void applyTheme() {
            setBackground(Theme.surface());
            setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.line()),
                    BorderFactory.createEmptyBorder(12, 14, 12, 14)));
        }
    }
}
