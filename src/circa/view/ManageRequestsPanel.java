package circa.view;

import circa.controller.AdminController;
import circa.model.BorrowRequest;
import circa.model.RequestStatus;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.table.DefaultTableModel;

  
public class ManageRequestsPanel extends RefreshablePanel {
    private static final String ALL = "All";

    private final AdminController controller;
    private final JComboBox<Object> statusBox = new JComboBox<>(new Object[]{
            RequestStatus.PENDING, RequestStatus.APPROVED, RequestStatus.REJECTED, RequestStatus.CANCELLED, ALL});
    private final JLabel pendingLabel = new JLabel();
    private final DefaultTableModel model = Widgets.readOnlyModel(
            "Request ID", "Request Date", "Student", "Book", "Purpose", "Status", "Decision Date");
    private final JTable table = new JTable(model);
    private final PerformanceLabel performance = new PerformanceLabel();
    private BorrowRequest[] rows = new BorrowRequest[0];

    public ManageRequestsPanel(AdminController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Borrow Requests"));
        top.add(new JLabel("Show:"));
        top.add(statusBox);
        top.add(pendingLabel);

        JButton viewButton = new JButton("View Request Form");
        JButton approveButton = new JButton("Approve");
        JButton rejectButton = new JButton("Reject");
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.add(viewButton);
        actions.add(approveButton);
        actions.add(rejectButton);
        actions.add(javax.swing.Box.createHorizontalStrut(20));
        actions.add(performance);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(actions, BorderLayout.SOUTH);

        statusBox.addActionListener(e -> refresh());
        viewButton.addActionListener(e -> {
            BorrowRequest request = selected();
            if (request != null) {
                showForm(request);
            }
        });
        approveButton.addActionListener(e -> approve());
        rejectButton.addActionListener(e -> reject());
    }

    private BorrowRequest selected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            Messages.info(this, "Select a request first.");
            return null;
        }
        return rows[row];
    }

    private void approve() {
        BorrowRequest request = selected();
        if (request != null) {
            Messages.show(this, controller.approveRequest(request.getId()));
            refresh();
        }
    }

    private void reject() {
        BorrowRequest request = selected();
        if (request == null) {
            return;
        }
        String reason = JOptionPane.showInputDialog(this, "Reason for rejecting (optional, the student will see it):",
                "Reject Request", JOptionPane.QUESTION_MESSAGE);
        if (reason != null) { 
            Messages.show(this, controller.rejectRequest(request.getId(), reason));
            refresh();
        }
    }

    private void showForm(BorrowRequest request) {
        String decision = request.isPending() ? "" : "\nDecision date: " + Formats.date(request.getDecisionDate())
                + (request.getDecisionNote().isEmpty() ? "" : "\nLibrarian's note: " + request.getDecisionNote());
        JTextArea text = new JTextArea("Request #" + request.getId()
                + "\nStatus: " + request.getStatus()
                + "\nRequest date: " + Formats.date(request.getRequestDate())
                + "\n\nStudent: " + request.getStudent().getName() + " (" + request.getStudent().getId() + ")"
                + "\nBook: " + request.getBook().getTitle() + " by " + request.getBook().getAuthor()
                + "\nBook ID: " + request.getBook().getId()
                + "\nCopies available: " + request.getBook().getAvailableCopies() + " of "
                + request.getBook().getTotalCopies()
                + "\nStudents in reservation queue: " + request.getBook().getReservations().size()
                + "\n\nPurpose / reason:\n" + request.getPurpose() + decision, 14, 44);
        text.setEditable(false);
        text.setLineWrap(true);
        text.setWrapStyleWord(true);
        text.setCaretPosition(0);
        JOptionPane.showMessageDialog(this, new JScrollPane(text), "Borrow Request Form",
                JOptionPane.PLAIN_MESSAGE);
    }

    @Override
    public void refresh() {
        Object choice = statusBox.getSelectedItem();
        rows = controller.borrowRequests(choice instanceof RequestStatus ? (RequestStatus) choice : null);
        performance.showStats(controller.lastRun());
        model.setRowCount(0);
        for (BorrowRequest request : rows) {
            model.addRow(new Object[]{request.getId(), Formats.date(request.getRequestDate()),
                    request.getStudent().getName() + " (" + request.getStudent().getId() + ")",
                    request.getBook().getTitle(), request.getPurpose(), request.getStatus(),
                    Formats.date(request.getDecisionDate())});
        }
        int pending = controller.pendingRequestCount();
        pendingLabel.setText(pending + " pending");
    }
}
