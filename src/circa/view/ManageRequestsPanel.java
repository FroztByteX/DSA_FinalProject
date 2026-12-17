package circa.view;

import circa.controller.AdminController;
import circa.model.BorrowRequest;
import circa.model.RequestStatus;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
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
    private final JButton viewButton = new JButton("View Request Form");
    private final JButton approveButton = new JButton("Approve");
    private final JButton rejectButton = new JButton("Reject");
    private final JPanel buttonBar = new JPanel(new GridLayout(1, 3, 8, 0));
    private BorrowRequest[] rows = new BorrowRequest[0];
    private int buttonSize = -1;

    public ManageRequestsPanel(AdminController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        Widgets.sortable(table);

        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filter.add(new JLabel("Show:"));
        filter.add(statusBox);
        filter.add(pendingLabel);

        styleAction(viewButton, null);
        styleAction(approveButton, Theme.APPROVE);
        styleAction(rejectButton, Theme.REJECT);
        buttonBar.add(viewButton);
        buttonBar.add(approveButton);
        buttonBar.add(rejectButton);

        JPanel top = new JPanel(new BorderLayout(12, 0));
        top.add(filter, BorderLayout.CENTER);
        top.add(buttonBar, BorderLayout.EAST);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.LEFT));
        footer.add(performance);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                fitButtons(getWidth());
            }
        });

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
        return rows[table.convertRowIndexToModel(row)];
    }

    private static void styleAction(JButton button, Color color) {
        if (color != null) {
            button.setBackground(color);
            button.setForeground(Color.WHITE);
        }
        button.setFocusPainted(false);
    }

    private void fitButtons(int width) {
        int size = width < 800 ? 0 : width < 1200 ? 1 : 2;
        if (size == buttonSize) {
            return;
        }
        buttonSize = size;
        float font = size == 0 ? 12f : size == 1 ? 13f : 15f;
        int vertical = size == 0 ? 6 : size == 1 ? 8 : 11;
        int horizontal = size == 0 ? 10 : size == 1 ? 16 : 26;
        for (JButton button : new JButton[]{viewButton, approveButton, rejectButton}) {
            button.setFont(button.getFont().deriveFont(Font.BOLD, font));
            button.setBorder(BorderFactory.createEmptyBorder(vertical, horizontal, vertical, horizontal));
        }
        buttonBar.revalidate();
        buttonBar.repaint();
    }

    private String summary(BorrowRequest request) {
        return "Request #" + request.getId() + "\nStudent: " + request.getStudent().getName()
                + " (" + request.getStudent().getId() + ")\nBook: " + request.getBook().getTitle();
    }

    private boolean alreadyDecided(BorrowRequest request, String action) {
        if (request.isPending()) {
            return false;
        }
        String status = request.getStatus().toString().toLowerCase();
        String date = request.getDecisionDate() == null ? "" : " on " + Formats.date(request.getDecisionDate());
        Messages.info(this, "Request #" + request.getId() + " was already " + status + date
                + ".\nOnly pending requests can be " + action + "d.");
        return true;
    }

    private void approve() {
        BorrowRequest request = selected();
        if (request == null || alreadyDecided(request, "approve")) {
            return;
        }
        int choice = JOptionPane.showOptionDialog(this,
                "Approve this borrow request?\n\n" + summary(request), "Approve Request",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE, null,
                new Object[]{"Approve", "Cancel"}, "Cancel");
        if (choice == 0) {
            Messages.show(this, controller.approveRequest(request.getId()));
            refresh();
        }
    }

    private void reject() {
        BorrowRequest request = selected();
        if (request == null || alreadyDecided(request, "reject")) {
            return;
        }
        JTextField reason = new JTextField(28);
        JPanel form = new JPanel(new BorderLayout(0, 6));
        form.add(new JLabel("<html>Reject this borrow request?<br><br>"
                + summary(request).replace("\n", "<br>")
                + "<br><br>Reason (optional, the student will see it):</html>"), BorderLayout.NORTH);
        form.add(reason, BorderLayout.CENTER);
        int choice = JOptionPane.showOptionDialog(this, form, "Reject Request",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE, null,
                new Object[]{"Reject", "Cancel"}, "Cancel");
        if (choice == 0) {
            Messages.show(this, controller.rejectRequest(request.getId(), reason.getText()));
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
