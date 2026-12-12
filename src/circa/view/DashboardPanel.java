package circa.view;

import circa.controller.StudentController;
import circa.model.Book;
import circa.model.BorrowRecord;
import circa.model.Student;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class DashboardPanel extends RefreshablePanel {
    private static final int CARD_WIDTH = 210;
    private static final int GAP = 16;
    private static final int MAX_RECENT = 8;

    private final Student student;
    private final StudentController controller;
    private final JLabel welcomeLabel = new JLabel();
    private final JLabel noticeLabel = new JLabel();
    private final JLabel availableLabel = new JLabel("0", SwingConstants.CENTER);
    private final JLabel borrowedLabel = new JLabel("0", SwingConstants.CENTER);
    private final JLabel dueTodayLabel = new JLabel("0", SwingConstants.CENTER);
    private final JLabel overdueLabel = new JLabel("0", SwingConstants.CENTER);
    private final JLabel pendingLabel = new JLabel("0", SwingConstants.CENTER);
    private int recentCount = 4;
    private final JPanel recentGrid = new JPanel(new GridLayout(1, 4, GAP, GAP));

    public DashboardPanel(Student student, StudentController controller) {
        this.student = student;
        this.controller = controller;
        setLayout(new BorderLayout(18, 18));
        welcomeLabel.setFont(welcomeLabel.getFont().deriveFont(java.awt.Font.BOLD, 24f));
        Theme.tint(welcomeLabel, null, Theme.Role.HEADING);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel stats = new JPanel(new GridLayout(1, 5, 12, 12));
        stats.add(statCard("Total Available Books", availableLabel));
        stats.add(statCard("Currently Borrowed Books", borrowedLabel));
        stats.add(statCard("Due Today", dueTodayLabel));
        stats.add(statCard("Overdue Books", overdueLabel));
        stats.add(statCard("Pending Borrow Requests", pendingLabel));

        JPanel top = new JPanel(new BorderLayout(14, 14));
        JPanel greeting = new JPanel(new GridLayout(0, 1));
        greeting.add(welcomeLabel);
        greeting.add(noticeLabel);
        top.add(greeting, BorderLayout.NORTH);
        top.add(stats, BorderLayout.CENTER);

        JPanel recent = new JPanel(new BorderLayout());
        javax.swing.JLabel heading = new JLabel("Recently added books");
        heading.setFont(heading.getFont().deriveFont(java.awt.Font.BOLD, 17f));
        Theme.tint(heading, null, Theme.Role.HEADING);
        heading.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        JPanel holder = new JPanel(new BorderLayout());
        holder.add(recentGrid, BorderLayout.NORTH);
        recent.add(heading, BorderLayout.NORTH);
        recent.add(holder, BorderLayout.CENTER);

        recentGrid.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                fitRecent();
            }
        });

        add(top, BorderLayout.NORTH);
        add(recent, BorderLayout.CENTER);
    }

    private JPanel statCard(String caption, JLabel value) {
        JPanel card = new JPanel(new BorderLayout());
        Theme.tint(card, Theme.Role.SURFACE, null);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(5, 0, 0, 0, Theme.GOLD),
                BorderFactory.createEmptyBorder(10, 8, 10, 8)));
        value.setFont(value.getFont().deriveFont(java.awt.Font.BOLD, 28f));
        Theme.tint(value, null, Theme.Role.HEADING);
        card.add(new JLabel("<html><center>" + caption + "</center></html>", SwingConstants.CENTER),
                BorderLayout.CENTER);
        card.add(value, BorderLayout.NORTH);
        return card;
    }

    private String dueTodayNotice(BorrowRecord[] dueToday) {
        if (dueToday.length == 0) {
            return " ";
        }
        StringBuilder titles = new StringBuilder();
        for (BorrowRecord record : dueToday) {
            if (titles.length() > 0) {
                titles.append(", ");
            }
            titles.append('"').append(record.getBook().getTitle()).append('"');
        }
        return "Due today (please return): " + titles;
    }

    @Override
    public void refresh() {
        welcomeLabel.setText("Welcome back, " + student.getName() + "!");
        availableLabel.setText(String.valueOf(controller.totalAvailableCopies()));
        borrowedLabel.setText(controller.activeLoanCount(student) + " / " + controller.maxActiveLoans());
        BorrowRecord[] dueToday = controller.dueToday(student);
        dueTodayLabel.setText(String.valueOf(dueToday.length));
        overdueLabel.setText(String.valueOf(controller.overdueCount(student)));
        noticeLabel.setText(dueTodayNotice(dueToday));
        pendingLabel.setText(String.valueOf(controller.pendingRequestCount(student)));

        renderRecent();
    }

    private void fitRecent() {
        if (recentGrid.getWidth() <= 0) {
            return;
        }
        int count = Math.min(MAX_RECENT, Math.max(1, (recentGrid.getWidth() + GAP) / (CARD_WIDTH + GAP)));
        if (count == recentCount) {
            return;
        }
        recentCount = count;
        recentGrid.setLayout(new GridLayout(1, recentCount, GAP, GAP));
        renderRecent();
    }

    private void renderRecent() {
        recentGrid.removeAll();
        Book[] recent = controller.recentBooks(recentCount);
        for (int i = 0; i < recentCount; i++) {
            recentGrid.add(i < recent.length ? new BookCardPanel(recent[i]) : new JPanel());
        }
        recentGrid.revalidate();
        recentGrid.repaint();
    }
}
