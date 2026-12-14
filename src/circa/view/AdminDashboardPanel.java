package circa.view;

import circa.controller.AdminController;
import circa.model.BorrowRecord;
import circa.model.BorrowRequest;
import circa.model.Librarian;
import circa.model.RequestStatus;
import circa.service.BookSort;
import circa.service.RecordSort;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.time.LocalDate;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableModel;

public class AdminDashboardPanel extends RefreshablePanel {
    private static final int MAX_ROWS = 50;

    private final Librarian librarian;
    private final AdminController controller;
    private final Banner banner = new Banner();
    private final StatCard booksCard = new StatCard("Book Titles", Theme.GOLD, StatCard.Icon.BOOKS);
    private final StatCard studentsCard = new StatCard("Registered Students", Theme.SKY, StatCard.Icon.PERSON);
    private final StatCard loansCard = new StatCard("Active Loans", Theme.VIOLET, StatCard.Icon.BOOKMARK);
    private final StatCard overdueCard = new StatCard("Overdue Loans", Theme.ALERT, StatCard.Icon.WARNING);
    private final StatCard pendingCard = new StatCard("Pending Requests", Theme.AMBER, StatCard.Icon.HOURGLASS);
    private final DefaultTableModel requestModel =
            Widgets.readOnlyModel("Request", "Student", "Book", "Requested");
    private final DefaultTableModel dueModel =
            Widgets.readOnlyModel("Student", "Book", "Due Date", "Status");

    public AdminDashboardPanel(Librarian librarian, AdminController controller, Navigator navigator) {
        this.librarian = librarian;
        this.controller = controller;
        setLayout(new BorderLayout(0, 18));
        setBorder(BorderFactory.createEmptyBorder(8, 10, 10, 10));

        JPanel stats = new JPanel(new GridLayout(1, 5, 14, 0));
        stats.setOpaque(false);
        stats.add(booksCard);
        stats.add(studentsCard);
        stats.add(loansCard);
        stats.add(overdueCard);
        stats.add(pendingCard);

        JPanel top = new JPanel(new BorderLayout(0, 16));
        top.setOpaque(false);
        top.add(banner, BorderLayout.NORTH);
        top.add(stats, BorderLayout.CENTER);

        JButton reviewButton = new JButton("Review requests");
        reviewButton.addActionListener(e -> navigator.navigateTo(AdminFrame.REQUESTS));
        JButton returnsButton = new JButton("Manage returns");
        returnsButton.addActionListener(e -> navigator.navigateTo(AdminFrame.RETURNS));

        JPanel lists = new JPanel(new GridLayout(1, 2, 14, 0));
        lists.setOpaque(false);
        lists.add(section("Pending borrow requests", reviewButton,
                new EmptyAwareTable(requestModel, "No pending requests")));
        lists.add(section("Due today and overdue", returnsButton,
                new EmptyAwareTable(dueModel, "Nothing is due today or overdue")));

        add(top, BorderLayout.NORTH);
        add(lists, BorderLayout.CENTER);
    }

    private JPanel section(String title, JButton action, JTable table) {
        JPanel card = new JPanel(new BorderLayout(0, 10)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.surface());
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
                g2.setColor(Theme.line());
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(14, 16, 16, 16));

        JLabel heading = new JLabel(title);
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 16f));
        Theme.tint(heading, null, Theme.Role.HEADING);
        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.add(heading, BorderLayout.CENTER);
        head.add(action, BorderLayout.EAST);

        table.setEnabled(false);
        card.add(head, BorderLayout.NORTH);
        card.add(new JScrollPane(table), BorderLayout.CENTER);
        return card;
    }

    @Override
    public void refresh() {
        LocalDate today = LocalDate.now();
        banner.setTitle("Welcome back, " + librarian.getName() + "!");

        int pending = controller.pendingRequestCount();
        BorrowRecord[] active = controller.activeRecords(RecordSort.OLDEST, null, null, false);
        int overdue = 0;
        int attention = 0;
        dueModel.setRowCount(0);
        for (BorrowRecord record : active) {
            boolean late = record.isOverdue(today);
            if (late) {
                overdue++;
            }
            if ((late || record.isDueToday(today)) && attention < MAX_ROWS) {
                attention++;
                dueModel.addRow(new Object[]{record.getStudent().getName(), record.getBook().getTitle(),
                        Formats.date(record.getDueDate()), record.getStatus(today)});
            }
        }

        booksCard.setValue(String.valueOf(controller.searchInventory("", BookSort.values()[0], null, null).length));
        studentsCard.setValue(String.valueOf(controller.students().length));
        loansCard.setValue(String.valueOf(active.length));
        overdueCard.setValue(String.valueOf(overdue));
        pendingCard.setValue(String.valueOf(pending));
        banner.setMessage(pending > 0
                ? pending + " borrow request" + (pending == 1 ? " is" : "s are") + " waiting for your review."
                : "No borrow requests are waiting. The library is up to date.");

        requestModel.setRowCount(0);
        BorrowRequest[] requests = controller.borrowRequests(RequestStatus.PENDING);
        for (int i = 0; i < requests.length && i < MAX_ROWS; i++) {
            BorrowRequest request = requests[i];
            requestModel.addRow(new Object[]{"#" + request.getId(), request.getStudent().getName(),
                    request.getBook().getTitle(), Formats.date(request.getRequestDate())});
        }
    }

    private static final class EmptyAwareTable extends JTable {
        private final String message;

        private EmptyAwareTable(TableModel model, String message) {
            super(model);
            this.message = message;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getRowCount() == 0) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setColor(Theme.muted());
                g2.setFont(getFont().deriveFont(Font.PLAIN, 14f));
                int width = g2.getFontMetrics().stringWidth(message);
                g2.drawString(message, Math.max(8, (getWidth() - width) / 2), Math.max(60, getParent().getHeight() / 3));
                g2.dispose();
            }
        }
    }
}
