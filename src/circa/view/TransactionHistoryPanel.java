package circa.view;

import circa.controller.StudentController;
import circa.model.Student;
import circa.model.Transaction;
import circa.service.TransactionSort;
import circa.structures.MyLinkedList;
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
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

public class TransactionHistoryPanel extends RefreshablePanel {
    private static final int PAGE_SIZE = 20;

    private final Student student;
    private final StudentController controller;
    private final JComboBox<TransactionSort> sortBox = new JComboBox<>(TransactionSort.values());
    private final DefaultTableModel model = Widgets.readOnlyModel("Transaction ID", "Type", "Book", "Date");
    private final JTable table = new JTable(model);
    private final JTextField searchField = new JTextField(24);
    private final JLabel pageLabel = new JLabel();
    private final PerformanceLabel performance = new PerformanceLabel();
    private final JButton previous = new JButton("< Previous");
    private final JButton next = new JButton("Next >");

    private Transaction[] all = new Transaction[0];
    private Transaction[] shown = new Transaction[0];
    private int page;

    public TransactionHistoryPanel(Student student, StudentController controller) {
        this.student = student;
        this.controller = controller;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        Widgets.sortable(table);

        sortBox.setPreferredSize(new Dimension(190, Math.max(32, sortBox.getPreferredSize().height)));
        JPanel sortControls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        sortControls.setOpaque(false);
        sortControls.add(new JLabel("Sort by:"));
        sortControls.add(sortBox);

        JPanel statsHolder = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        statsHolder.setOpaque(false);
        statsHolder.add(performance);

        JPanel sortRow = new JPanel(new BorderLayout(20, 0));
        sortRow.setOpaque(false);
        sortRow.add(sortControls, BorderLayout.WEST);
        sortRow.add(statsHolder, BorderLayout.CENTER);

        searchField.setPreferredSize(new Dimension(300, Math.max(32, searchField.getPreferredSize().height)));
        searchField.setToolTipText("Search by ID, type, book title or date");
        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        searchRow.setOpaque(false);
        searchRow.add(new JLabel("Search:"));
        searchRow.add(searchField);

        JPanel top = new JPanel(new BorderLayout(0, 8));
        top.setOpaque(false);
        top.setBorder(BorderFactory.createEmptyBorder(2, 0, 6, 0));
        top.add(sortRow, BorderLayout.NORTH);
        top.add(searchRow, BorderLayout.SOUTH);

        JPanel navigation = new JPanel(new FlowLayout(FlowLayout.LEFT));
        navigation.setBorder(BorderFactory.createTitledBorder("Browse Records"));
        navigation.add(previous);
        navigation.add(next);
        navigation.add(pageLabel);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(navigation, BorderLayout.SOUTH);

        sortBox.addActionListener(e -> loadTable());
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                applyFilter();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                applyFilter();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                applyFilter();
            }
        });
        previous.addActionListener(e -> {
            page--;
            showPage();
        });
        next.addActionListener(e -> {
            page++;
            showPage();
        });
    }

    @Override
    public void refresh() {
        loadTable();
    }

    private void loadTable() {
        all = controller.transactions(student, (TransactionSort) sortBox.getSelectedItem());
        performance.showStats(controller.lastRun());
        applyFilter();
    }

    private void applyFilter() {
        String key = searchField.getText().trim().toLowerCase();
        if (key.isEmpty()) {
            shown = all;
        } else {
            MyLinkedList<Transaction> matches = new MyLinkedList<>();
            for (Transaction t : all) {
                if (matches(t, key)) {
                    matches.add(t);
                }
            }
            shown = matches.toArray(new Transaction[0]);
        }
        page = 0;
        showPage();
    }

    private boolean matches(Transaction t, String key) {
        return String.valueOf(t.getId()).contains(key)
                || t.getType().toString().toLowerCase().contains(key)
                || t.getBook().getTitle().toLowerCase().contains(key)
                || Formats.date(t.getDate()).contains(key);
    }

    private void showPage() {
        int total = shown.length;
        int pages = Math.max(1, (total + PAGE_SIZE - 1) / PAGE_SIZE);
        page = Math.max(0, Math.min(page, pages - 1));
        model.setRowCount(0);
        int from = page * PAGE_SIZE;
        int to = Math.min(total, from + PAGE_SIZE);
        for (int i = from; i < to; i++) {
            Transaction t = shown[i];
            model.addRow(new Object[]{t.getId(), t.getType(), t.getBook().getTitle(), Formats.date(t.getDate())});
        }
        previous.setEnabled(page > 0);
        next.setEnabled(page < pages - 1);
        if (total == 0) {
            pageLabel.setText(all.length == 0 ? "No transactions yet." : "No matching transactions.");
        } else {
            pageLabel.setText("Page " + (page + 1) + " of " + pages + "  |  Records " + (from + 1) + "-" + to
                    + " of " + total);
        }
    }
}
