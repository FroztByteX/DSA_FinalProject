package circa.view;

import circa.controller.StudentController;
import circa.model.Book;
import circa.model.BorrowRecord;
import circa.model.Student;
import java.awt.BorderLayout;
<<<<<<< HEAD
import java.awt.Dimension;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
=======
import java.awt.GridLayout;
import javax.swing.BorderFactory;
>>>>>>> a821a9f (90% changes)
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class DashboardPanel extends RefreshablePanel {
    private static final int RECENT_COUNT = 4;

    private final Student student;
    private final StudentController controller;
<<<<<<< HEAD
    private final Navigator navigator;
=======
>>>>>>> a821a9f (90% changes)
    private final JLabel welcomeLabel = new JLabel();
    private final JLabel noticeLabel = new JLabel();
    private final JLabel availableLabel = new JLabel("0", SwingConstants.CENTER);
    private final JLabel borrowedLabel = new JLabel("0", SwingConstants.CENTER);
    private final JLabel dueTodayLabel = new JLabel("0", SwingConstants.CENTER);
    private final JLabel overdueLabel = new JLabel("0", SwingConstants.CENTER);
    private final JLabel pendingLabel = new JLabel("0", SwingConstants.CENTER);
<<<<<<< HEAD
    private final JPanel recentGrid = new JPanel(new GridLayout(1, RECENT_COUNT, 10, 10));

    public DashboardPanel(Student student, StudentController controller, Navigator navigator) {
        this.student = student;
        this.controller = controller;
        this.navigator = navigator;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel stats = new JPanel(new GridLayout(1, 5, 10, 10));
=======
    private final JPanel recentGrid = new JPanel(new GridLayout(1, RECENT_COUNT, 16, 16));

    public DashboardPanel(Student student, StudentController controller) {
        this.student = student;
        this.controller = controller;
        setLayout(new BorderLayout(18, 18));
        welcomeLabel.setFont(welcomeLabel.getFont().deriveFont(java.awt.Font.BOLD, 24f));
        welcomeLabel.setForeground(Theme.NAVY);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel stats = new JPanel(new GridLayout(1, 5, 12, 12));
>>>>>>> a821a9f (90% changes)
        stats.add(statCard("Total Available Books", availableLabel));
        stats.add(statCard("Currently Borrowed Books", borrowedLabel));
        stats.add(statCard("Due Today", dueTodayLabel));
        stats.add(statCard("Overdue Books", overdueLabel));
        stats.add(statCard("Pending Borrow Requests", pendingLabel));

<<<<<<< HEAD
        JPanel top = new JPanel(new BorderLayout(10, 10));
=======
        JPanel top = new JPanel(new BorderLayout(14, 14));
>>>>>>> a821a9f (90% changes)
        JPanel greeting = new JPanel(new GridLayout(0, 1));
        greeting.add(welcomeLabel);
        greeting.add(noticeLabel);
        top.add(greeting, BorderLayout.NORTH);
        top.add(stats, BorderLayout.CENTER);

        JPanel recent = new JPanel(new BorderLayout());
<<<<<<< HEAD
        recent.setBorder(BorderFactory.createTitledBorder("Recently Added Books"));
        recent.add(recentGrid, BorderLayout.CENTER);

        JPanel quick = new JPanel(new GridLayout(0, 1, 10, 10));
        quick.setBorder(BorderFactory.createTitledBorder("Quick Actions"));
        JButton search = new JButton("Search Books");
        JButton borrow = new JButton("Borrow Books");
        search.addActionListener(e -> navigator.navigateTo(StudentFrame.CATALOG));
        borrow.addActionListener(e -> navigator.navigateTo(StudentFrame.BORROW));
        quick.add(search);
        quick.add(borrow);
        quick.add(new JLabel());
        quick.add(new JLabel());
        JPanel quickWrapper = new JPanel(new BorderLayout());
        quickWrapper.add(quick, BorderLayout.CENTER);
        quickWrapper.setPreferredSize(new Dimension(220, 0));

        add(top, BorderLayout.NORTH);
        add(recent, BorderLayout.CENTER);
        add(quickWrapper, BorderLayout.EAST);
=======
        javax.swing.JLabel heading = new JLabel("Recently added books");
        heading.setFont(heading.getFont().deriveFont(java.awt.Font.BOLD, 17f));
        heading.setForeground(Theme.NAVY);
        heading.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        JPanel holder = new JPanel(new BorderLayout());
        holder.add(recentGrid, BorderLayout.NORTH);
        recent.add(heading, BorderLayout.NORTH);
        recent.add(holder, BorderLayout.CENTER);

        add(top, BorderLayout.NORTH);
        add(recent, BorderLayout.CENTER);
>>>>>>> a821a9f (90% changes)
    }

    private JPanel statCard(String caption, JLabel value) {
        JPanel card = new JPanel(new BorderLayout());
<<<<<<< HEAD
        card.setBorder(BorderFactory.createTitledBorder(caption));
        card.add(value, BorderLayout.CENTER);
=======
        card.setBackground(java.awt.Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(5, 0, 0, 0, Theme.GOLD),
                BorderFactory.createEmptyBorder(10, 8, 10, 8)));
        value.setFont(value.getFont().deriveFont(java.awt.Font.BOLD, 28f));
        value.setForeground(Theme.NAVY);
        card.add(new JLabel("<html><center>" + caption + "</center></html>", SwingConstants.CENTER),
                BorderLayout.CENTER);
        card.add(value, BorderLayout.NORTH);
>>>>>>> a821a9f (90% changes)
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

        recentGrid.removeAll();
        Book[] recent = controller.recentBooks(RECENT_COUNT);
        for (int i = 0; i < RECENT_COUNT; i++) {
            recentGrid.add(i < recent.length ? new BookCardPanel(recent[i]) : new JPanel());
        }
        recentGrid.revalidate();
        recentGrid.repaint();
    }
}
