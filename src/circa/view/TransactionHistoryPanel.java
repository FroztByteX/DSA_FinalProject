package circa.view;

import circa.controller.StudentController;
import circa.model.Student;
import circa.model.Transaction;
import circa.service.TransactionSort;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class TransactionHistoryPanel extends RefreshablePanel {
    private final Student student;
    private final StudentController controller;
    private final JComboBox<TransactionSort> sortBox = new JComboBox<>(TransactionSort.values());
    private final DefaultTableModel model = Widgets.readOnlyModel("Transaction ID", "Type", "Book", "Date");
    private final JTable table = new JTable(model);
    private final JLabel cursorLabel = new JLabel();
    private final PerformanceLabel performance = new PerformanceLabel();

    public TransactionHistoryPanel(Student student, StudentController controller) {
        this.student = student;
        this.controller = controller;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        Widgets.sortable(table);

        // Sort controls on the left (wide enough to read "Newest first"), performance info on the right.
        sortBox.setPreferredSize(new Dimension(190, Math.max(32, sortBox.getPreferredSize().height)));
        JPanel sortControls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        sortControls.setOpaque(false);
        sortControls.add(new JLabel("Sort by:"));
        sortControls.add(sortBox);

        JPanel statsHolder = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        statsHolder.setOpaque(false);
        statsHolder.add(performance);

        JPanel top = new JPanel(new BorderLayout(20, 0));
        top.setOpaque(false);
        top.setBorder(BorderFactory.createEmptyBorder(2, 0, 6, 0));
        top.add(sortControls, BorderLayout.WEST);
        top.add(statsHolder, BorderLayout.CENTER);

        JButton previous = new JButton("< Previous");
        JButton next = new JButton("Next >");
        JPanel navigation = new JPanel(new FlowLayout(FlowLayout.LEFT));
        navigation.setBorder(BorderFactory.createTitledBorder("Browse Records"));
        navigation.add(previous);
        navigation.add(next);
        navigation.add(cursorLabel);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(navigation, BorderLayout.SOUTH);

        sortBox.addActionListener(e -> loadTable());
        previous.addActionListener(e -> {
            controller.moveHistoryPrevious(student);
            showCursor();
        });
        next.addActionListener(e -> {
            controller.moveHistoryNext(student);
            showCursor();
        });
    }

    @Override
    public void refresh() {
        controller.resetHistoryCursor(student);
        loadTable();
        showCursor();
    }

    private void loadTable() {
        model.setRowCount(0);
        Transaction[] sorted = controller.transactions(student, (TransactionSort) sortBox.getSelectedItem());
        performance.showStats(controller.lastRun());
        for (Transaction t : sorted) {
            model.addRow(new Object[]{t.getId(), t.getType(), t.getBook().getTitle(), Formats.date(t.getDate())});
        }
    }

    private void showCursor() {
        Transaction current = controller.currentTransaction(student);
        if (current == null) {
            cursorLabel.setText("No transactions yet.");
            return;
        }
        cursorLabel.setText("Record " + controller.historyPosition(student) + " of " + controller.historySize(student)
                + ": " + current.getType() + " - " + current.getBook().getTitle() + " on "
                + Formats.date(current.getDate()));
    }
}
