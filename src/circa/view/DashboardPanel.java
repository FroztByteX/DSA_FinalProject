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
    private static final int DEFAULT_CARD_HEIGHT = 340;
    private static final int DEFAULT_COMPACT_HEIGHT = 270;
    private static final int SYNOPSIS_EXTRA = 130;

    private final Student student;
    private final StudentController controller;
    private final Banner banner = new Banner();
    private final StatCard availableCard = new StatCard("Available Books", Theme.GOLD, StatCard.Icon.BOOKS);
    private final StatCard borrowedCard = new StatCard("Currently Borrowed", Theme.SKY, StatCard.Icon.BOOKMARK);
    private final StatCard dueTodayCard = new StatCard("Due Today", Theme.AMBER, StatCard.Icon.CLOCK);
    private final StatCard overdueCard = new StatCard("Overdue Books", Theme.ALERT, StatCard.Icon.WARNING);
    private final StatCard pendingCard = new StatCard("Pending Requests", Theme.VIOLET, StatCard.Icon.HOURGLASS);
    private int recentCols = 4;
    private int recentRows = 1;
    private boolean showSynopsis;
    private boolean compact;
    private int cardHeight;
    private int compactHeight;
    private final JPanel recentGrid = new JPanel(new GridLayout(1, 4, GAP, GAP));
    private final JPanel holder = new JPanel(new BorderLayout());

    public DashboardPanel(Student student, StudentController controller, Navigator navigator) {
        this.student = student;
        this.controller = controller;
        availableCard.setHint("Ready to borrow");
        borrowedCard.setCompactCaption("Borrowed");
        pendingCard.setCompactCaption("Pending");
        borrowedCard.setAction("Open My Borrowed Books", () -> navigator.navigateTo(StudentFrame.MY_BORROWED));
        dueTodayCard.setAction("Open My Borrowed Books to return what is due today",
                () -> navigator.navigateTo(StudentFrame.MY_BORROWED));
        overdueCard.setAction("Open My Borrowed Books to return overdue books",
                () -> navigator.navigateTo(StudentFrame.MY_BORROWED));
        pendingCard.setAction("Open Borrow Books to follow your requests",
                () -> navigator.navigateTo(StudentFrame.BORROW));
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
        holder.setOpaque(false);
        recentGrid.setOpaque(false);
        holder.add(recentGrid, BorderLayout.CENTER);
        recent.add(heading, BorderLayout.NORTH);
        recent.add(holder, BorderLayout.CENTER);

        holder.addComponentListener(new ComponentAdapter() {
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
        int active = controller.activeLoanCount(student);
        int slotsLeft = Math.max(0, controller.maxActiveLoans() - active);
        borrowedCard.setValue(active + " / " + controller.maxActiveLoans());
        borrowedCard.setHint(slotsLeft == 0 ? "Limit reached" : slotsLeft + (slotsLeft == 1 ? " slot left" : " slots left"));
        borrowedCard.setTone(slotsLeft == 0 ? StatCard.Tone.ATTENTION : StatCard.Tone.NORMAL);
        BorrowRecord[] dueToday = controller.dueToday(student);
        int overdue = controller.overdueCount(student);
        int pending = controller.pendingRequestCount(student);
        dueTodayCard.setValue(String.valueOf(dueToday.length));
        dueTodayCard.setHint(dueToday.length == 0 ? "Nothing due" : "Return today");
        dueTodayCard.setTone(dueToday.length == 0 ? StatCard.Tone.CALM : StatCard.Tone.ATTENTION);
        overdueCard.setValue(String.valueOf(overdue));
        overdueCard.setHint(overdue == 0 ? "All on time" : "Return now");
        overdueCard.setTone(overdue == 0 ? StatCard.Tone.CALM : StatCard.Tone.ATTENTION);
        pendingCard.setValue(String.valueOf(pending));
        pendingCard.setHint(pending == 0 ? "None waiting" : "In review");
        pendingCard.setTone(pending == 0 ? StatCard.Tone.CALM : StatCard.Tone.NORMAL);
        banner.setMessage(message(dueToday, overdue));

        renderRecent();
    }

    private void measureCards() {
        if (cardHeight != 0) {
            return;
        }
        Book[] sample = controller.recentBooks(1);
        if (sample.length == 0) {
            cardHeight = DEFAULT_CARD_HEIGHT;
            compactHeight = DEFAULT_COMPACT_HEIGHT;
            return;
        }
        cardHeight = new BookCardPanel(sample[0]).getPreferredSize().height;
        compactHeight = new BookCardPanel(sample[0], true).getPreferredSize().height;
    }

    private static int rowsThatFit(int available, int height) {
        return Math.max(1, (available + GAP) / (height + GAP));
    }

    private void fitRecent() {
        if (holder.getWidth() <= 0 || holder.getHeight() <= 0) {
            return;
        }
        measureCards();
        int cols = Math.max(1, (holder.getWidth() + GAP) / (CARD_WIDTH + GAP));
        int available = holder.getHeight();
        int fullRows = rowsThatFit(available, cardHeight);
        int compactRows = rowsThatFit(available, compactHeight);
        boolean useCompact = compactRows > fullRows;
        int rows = useCompact ? compactRows : fullRows;
        int spare = (available - (rows - 1) * GAP) / rows - (useCompact ? compactHeight : cardHeight);
        boolean synopsis = !useCompact && spare >= SYNOPSIS_EXTRA;
        if (cols == recentCols && rows == recentRows && synopsis == showSynopsis && useCompact == compact) {
            return;
        }
        recentCols = cols;
        recentRows = rows;
        showSynopsis = synopsis;
        compact = useCompact;
        recentGrid.setLayout(new GridLayout(recentRows, recentCols, GAP, GAP));
        renderRecent();
    }

    private void renderRecent() {
        recentGrid.removeAll();
        int slots = recentRows * recentCols;
        Book[] recent = controller.recentBooks(slots);
        for (int i = 0; i < slots; i++) {
            if (i < recent.length) {
                BookCardPanel card = new BookCardPanel(recent[i], compact);
                card.setSynopsisVisible(showSynopsis);
                recentGrid.add(card);
            } else {
                recentGrid.add(new JPanel());
            }
        }
        recentGrid.revalidate();
        recentGrid.repaint();
    }
}
