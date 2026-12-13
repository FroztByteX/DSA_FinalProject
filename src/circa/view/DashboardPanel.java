package circa.view;

import circa.controller.StudentController;
import circa.model.Book;
import circa.model.BorrowRecord;
import circa.model.Student;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class DashboardPanel extends RefreshablePanel {
    private static final int CARD_WIDTH = 210;
    private static final int GAP = 16;
    private static final int MAX_RECENT = 8;

    private final Student student;
    private final StudentController controller;
    private final Banner banner = new Banner();
    private final StatCard availableCard = new StatCard("Available Books", Theme.GOLD);
    private final StatCard borrowedCard = new StatCard("Currently Borrowed", Theme.SKY);
    private final StatCard dueTodayCard = new StatCard("Due Today", Theme.AMBER);
    private final StatCard overdueCard = new StatCard("Overdue Books", Theme.ALERT);
    private final StatCard pendingCard = new StatCard("Pending Requests", Theme.VIOLET);
    private int recentCount = 4;
    private final JPanel recentGrid = new JPanel(new GridLayout(1, 4, GAP, GAP));

    public DashboardPanel(Student student, StudentController controller) {
        this.student = student;
        this.controller = controller;
        setLayout(new BorderLayout(0, 18));
        setBorder(BorderFactory.createEmptyBorder(8, 10, 10, 10));

        JPanel stats = new JPanel(new GridLayout(1, 5, 14, 0));
        stats.setOpaque(false);
        stats.add(availableCard);
        stats.add(borrowedCard);
        stats.add(dueTodayCard);
        stats.add(overdueCard);
        stats.add(pendingCard);

        JPanel top = new JPanel(new BorderLayout(0, 16));
        top.setOpaque(false);
        top.add(banner, BorderLayout.NORTH);
        top.add(stats, BorderLayout.CENTER);

        JPanel recent = new JPanel(new BorderLayout());
        recent.setOpaque(false);
        JLabel heading = new JLabel("Recently added books");
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 18f));
        Theme.tint(heading, null, Theme.Role.HEADING);
        heading.setBorder(BorderFactory.createEmptyBorder(0, 2, 10, 0));
        JPanel holder = new JPanel(new BorderLayout());
        holder.setOpaque(false);
        recentGrid.setOpaque(false);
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

    private String dueTodayNotice(BorrowRecord[] dueToday) {
        StringBuilder titles = new StringBuilder();
        for (BorrowRecord record : dueToday) {
            if (titles.length() > 0) {
                titles.append(", ");
            }
            titles.append('"').append(record.getBook().getTitle()).append('"');
        }
        return "Due today (please return): " + titles;
    }

    private String message(BorrowRecord[] dueToday, int overdue) {
        if (overdue > 0) {
            return "You have " + overdue + " overdue book" + (overdue == 1 ? "" : "s")
                    + ". Please return " + (overdue == 1 ? "it" : "them") + " to keep borrowing.";
        }
        if (dueToday.length > 0) {
            return dueTodayNotice(dueToday);
        }
        return "Browse the catalog and request your next read.";
    }

    @Override
    public void refresh() {
        banner.setTitle("Welcome back, " + student.getName() + "!");
        availableCard.setValue(String.valueOf(controller.totalAvailableCopies()));
        borrowedCard.setValue(controller.activeLoanCount(student) + " / " + controller.maxActiveLoans());
        BorrowRecord[] dueToday = controller.dueToday(student);
        int overdue = controller.overdueCount(student);
        dueTodayCard.setValue(String.valueOf(dueToday.length));
        overdueCard.setValue(String.valueOf(overdue));
        pendingCard.setValue(String.valueOf(controller.pendingRequestCount(student)));
        banner.setMessage(message(dueToday, overdue));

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
