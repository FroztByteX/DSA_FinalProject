package circa.view;

import circa.controller.StudentController;
import circa.model.Book;
import circa.model.BorrowRequest;
import circa.model.Student;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public class BorrowBooksPanel extends RefreshablePanel {
    private final Student student;
    private final StudentController controller;
    private final JTextField bookIdField = new JTextField(12);
    private final DefaultTableModel model = Widgets.readOnlyModel("Book ID", "Title", "Queue Position");
    private final JTable table = new JTable(model);
    private final DefaultTableModel requestModel = Widgets.readOnlyModel(
            "Request ID", "Book", "Request Date", "Status", "Decision Date", "Librarian's Note");
    private final JTable requestTable = new JTable(requestModel);
    private Book[] rows = new Book[0];
    private BorrowRequest[] requestRows = new BorrowRequest[0];

    public BorrowBooksPanel(Student student, StudentController controller) {
        this.student = student;
        this.controller = controller;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton borrow = new JButton("Request to Borrow");
        JButton reserve = new JButton("Reserve");
        JPanel entry = new JPanel(new FlowLayout(FlowLayout.LEFT));
        entry.add(new JLabel("Book ID:"));
        entry.add(bookIdField);
        entry.add(borrow);
        entry.add(reserve);
        JPanel top = new JPanel(new BorderLayout());
        top.setBorder(BorderFactory.createTitledBorder("Request to Borrow or Reserve a Book"));
        top.add(entry, BorderLayout.NORTH);
        JLabel limits = Widgets.hint("Limits: " + controller.maxActiveLoans() + " books at a time, "
                + controller.loanDays() + "-day loans, " + controller.maxReservations()
                + " reservations, no borrowing while a book is overdue.");
        limits.setBorder(BorderFactory.createEmptyBorder(0, 8, 6, 8));
        top.add(limits, BorderLayout.SOUTH);

        JButton cancelRequest = new JButton("Cancel Selected Borrow Request");
        JPanel requests = new JPanel(new BorderLayout());
        requests.setBorder(BorderFactory.createTitledBorder("My Borrow Requests (sent to the librarian)"));
        requests.add(new JScrollPane(requestTable), BorderLayout.CENTER);
        requests.add(cancelRequest, BorderLayout.SOUTH);

        JButton cancel = new JButton("Cancel Selected Reservation");
        JPanel pending = new JPanel(new BorderLayout());
        pending.setBorder(BorderFactory.createTitledBorder("My Reservations (waiting for a copy)"));
        pending.add(new JScrollPane(table), BorderLayout.CENTER);
        pending.add(cancel, BorderLayout.SOUTH);

        JPanel tables = new JPanel(new GridLayout(0, 1, 10, 10));
        tables.add(requests);
        tables.add(pending);

        add(top, BorderLayout.NORTH);
        add(tables, BorderLayout.CENTER);

        borrow.addActionListener(e -> {
            requestBorrow();
            refresh();
        });
        cancelRequest.addActionListener(e -> {
            int row = requestTable.getSelectedRow();
            if (row < 0) {
                Messages.info(this, "Select a borrow request first.");
                return;
            }
            Messages.show(this, controller.cancelBorrowRequest(student, requestRows[row].getId()));
            refresh();
        });
        reserve.addActionListener(e -> {
            Messages.show(this, controller.reserve(student, bookIdField.getText()));
            refresh();
        });
        cancel.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                Messages.info(this, "Select a reservation first.");
                return;
            }
            Messages.show(this, controller.cancelReservation(student, rows[row].getId()));
            refresh();
        });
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
        for (BorrowRequest request : requestRows) {
            requestModel.addRow(new Object[]{request.getId(), request.getBook().getTitle(),
                    Formats.date(request.getRequestDate()), request.getStatus(),
                    Formats.date(request.getDecisionDate()), request.getDecisionNote()});
        }
        rows = controller.pendingReservations(student);
        model.setRowCount(0);
        for (Book book : rows) {
            model.addRow(new Object[]{book.getId(), book.getTitle(), controller.queuePosition(student, book)});
        }
    }
}
