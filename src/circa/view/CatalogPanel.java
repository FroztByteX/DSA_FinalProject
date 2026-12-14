package circa.view;

import circa.controller.StudentController;
import circa.model.Book;
import circa.model.BorrowRecord;
import circa.model.Student;
import circa.service.BookSort;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ScrollPaneConstants;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;

public class CatalogPanel extends RefreshablePanel {
    private static final int CARD_WIDTH = 220;
    private static final int GAP = 10;
    private static final int SEARCH_MIN_WIDTH = 280;
    private static final int MAX_COLUMNS = 8;
    private static final int PAGE_SIZE = 12;
    private static final int SCROLL_STEP = 32;
    private static final String ALL_CATEGORIES = "All Categories";

    private final Student student;
    private final StudentController controller;
    private final JTextField searchField = new JTextField();
    private final JComboBox<String> categoryBox = new JComboBox<>();
    private final JComboBox<BookSort> sortBox = new JComboBox<>(BookSort.values());
    private final JPanel cardGrid = new JPanel(new GridLayout(0, 4, GAP, GAP));
    private final JScrollPane scroll;
    private final JPanel pagination = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 5));
    private final DateRangeBar releaseFilter = new DateRangeBar("Release date", () -> runSearch(true));
    private final JPanel north = new JPanel(new GridBagLayout());
    private final JLabel filterLabel = new JLabel("Filter by:");
    private final JLabel sortLabel = new JLabel("Sort by:");
    private boolean narrowToolbar;
    private final PerformanceLabel performance = new PerformanceLabel();
    private Book[] results = new Book[0];
    private int page = 1;
    private int columns = 4;
    private boolean loading;

    public CatalogPanel(Student student, StudentController controller) {
        this.student = student;
        this.controller = controller;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // One line when there is room; when the window is narrower the search bar gets its own
        // full-width row so it never shrinks to nothing.
        searchField.setPreferredSize(new Dimension(SEARCH_MIN_WIDTH, searchField.getPreferredSize().height));
        searchField.setMinimumSize(new Dimension(SEARCH_MIN_WIDTH, 0));
        north.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                layoutToolbar();
            }
        });
        layoutToolbar();

        GridView gridView = new GridView();
        gridView.add(cardGrid, BorderLayout.NORTH);
        scroll = new JScrollPane(gridView, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(BorderFactory.createEmptyBorder());

        add(north, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        scroll.getViewport().addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                fitGrid();
            }
        });
        JPanel south = new JPanel(new BorderLayout(0, 5));
        south.add(pagination, BorderLayout.CENTER);
        south.add(performance, BorderLayout.SOUTH);
        add(south, BorderLayout.SOUTH);

        Widgets.liveSearch(searchField, () -> runSearch(true));
        categoryBox.addActionListener(e -> {
            if (!loading) {
                runSearch(true);
            }
        });
        sortBox.addActionListener(e -> {
            if (!loading) {
                runSearch(true);
            }
        });
    }

    private void layoutToolbar() {
        int others = filterLabel.getPreferredSize().width + categoryBox.getPreferredSize().width
                + sortLabel.getPreferredSize().width + sortBox.getPreferredSize().width
                + releaseFilter.getPreferredSize().width + 60;
        boolean narrow = north.getWidth() > 0 && north.getWidth() < SEARCH_MIN_WIDTH + others;
        if (north.getComponentCount() > 0 && narrow == narrowToolbar) {
            return;
        }
        narrowToolbar = narrow;
        north.removeAll();
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;
        if (narrow) {
            c.gridx = 0;
            c.gridy = 0;
            c.gridwidth = 5;
            c.weightx = 1;
            c.insets = new Insets(0, 0, 8, 0);
            north.add(searchField, c);
            c.gridy = 1;
        } else {
            c.gridy = 0;
            c.weightx = 1;
            c.insets = new Insets(0, 0, 0, 12);
            north.add(searchField, c);
        }
        c.weightx = 0;
        c.gridwidth = 1;
        c.gridx = GridBagConstraints.RELATIVE;
        c.insets = new Insets(0, 0, 0, 5);
        north.add(filterLabel, c);
        c.insets = new Insets(0, 0, 0, 12);
        north.add(categoryBox, c);
        c.insets = new Insets(0, 0, 0, 5);
        north.add(sortLabel, c);
        c.insets = new Insets(0, 0, 0, 12);
        north.add(sortBox, c);
        c.insets = new Insets(0, 0, 0, 0);
        c.weightx = narrow ? 1 : 0;
        north.add(releaseFilter, c);
        north.revalidate();
        north.repaint();
    }

    @Override
    public void refresh() {
        loading = true;
        Object selected = categoryBox.getSelectedItem();
        categoryBox.removeAllItems();
        categoryBox.addItem(ALL_CATEGORIES);
        for (String category : controller.categories()) {
            categoryBox.addItem(category);
        }
        categoryBox.setSelectedItem(selected == null ? ALL_CATEGORIES : selected);
        loading = false;
        runSearch(false);
    }

    private void runSearch(boolean resetPage) {
        String category = (String) categoryBox.getSelectedItem();
        results = controller.searchBooks(searchField.getText(),
                ALL_CATEGORIES.equals(category) ? null : category, (BookSort) sortBox.getSelectedItem(),
                releaseFilter.getFrom(), releaseFilter.getTo());
        performance.showStats(controller.lastRun());
        if (resetPage) {
            page = 1;
        }
        renderPage();
        if (resetPage) {
            scrollToTop();
        }
    }

    private void scrollToTop() {
        scroll.getViewport().setViewPosition(new Point(0, 0));
    }

    private void fitGrid() {
        int width = scroll.getViewport().getWidth();
        int height = scroll.getViewport().getHeight();
        if (width <= 0 || height <= 0) {
            return;
        }
        int newColumns = Math.min(MAX_COLUMNS, Math.max(1, (width + GAP) / (CARD_WIDTH + GAP)));
        if (newColumns == columns) {
            return;
        }
        columns = newColumns;
        cardGrid.setLayout(new GridLayout(0, columns, GAP, GAP));
        cardGrid.revalidate();
        cardGrid.repaint();
    }

    private int totalPages() {
        return Math.max(1, (results.length + PAGE_SIZE - 1) / PAGE_SIZE);
    }

    private void renderPage() {
        page = Math.min(Math.max(page, 1), totalPages());
        cardGrid.removeAll();
        int start = (page - 1) * PAGE_SIZE;
        int end = Math.min(results.length, start + PAGE_SIZE);
        for (int index = start; index < end; index++) {
            Book book = results[index];
            CatalogCardPanel card = new CatalogCardPanel(book, e -> BookCardPanel.showDetails(this, book), e -> borrow(book));
            cardGrid.add(card);
        }
        cardGrid.revalidate();
        cardGrid.repaint();
        renderPagination();
    }

    private void renderPagination() {
        pagination.removeAll();
        JButton previous = new JButton("< Prev");
        previous.setEnabled(page > 1);
        previous.addActionListener(e -> goToPage(page - 1));
        pagination.add(previous);
        for (int p = 1; p <= totalPages(); p++) {
            int target = p;
            JButton number = new JButton(String.valueOf(p));
            number.setEnabled(p != page);
            number.addActionListener(e -> goToPage(target));
            pagination.add(number);
        }
        JButton next = new JButton("Next >");
        next.setEnabled(page < totalPages());
        next.addActionListener(e -> goToPage(page + 1));
        pagination.add(next);
        pagination.revalidate();
        pagination.repaint();
    }

    private void goToPage(int target) {
        page = target;
        renderPage();
        scrollToTop();
    }

    private boolean holdsBook(Book book) {
        for (BorrowRecord record : controller.activeLoans(student)) {
            if (record.getBook() == book) {
                return true;
            }
        }
        return false;
    }

    private void borrow(Book book) {
        String problem = controller.borrowRequestProblem(student, book.getId());
        if (problem == null) {
            BorrowRequestDialog.open(this, student, controller, book);
        } else if (!book.isAvailable() && !holdsBook(book) && controller.borrowRestriction(student) == null) {
            if (Messages.confirm(this, "No copies are available right now. Reserve this book instead?")) {
                Messages.show(this, controller.reserve(student, book.getId()));
            }
        } else {
            Messages.info(this, problem);
        }
        runSearch(false);
    }

    private static final class GridView extends JPanel implements Scrollable {
        private GridView() {
            super(new BorderLayout());
        }

        @Override
        public java.awt.Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visible, int orientation, int direction) {
            return SCROLL_STEP;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visible, int orientation, int direction) {
            return orientation == SwingConstants.VERTICAL ? Math.max(SCROLL_STEP, visible.height - SCROLL_STEP)
                    : visible.width;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }
}
