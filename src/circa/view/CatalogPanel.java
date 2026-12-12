package circa.view;

import circa.controller.StudentController;
import circa.model.Book;
import circa.model.BorrowRecord;
import circa.model.Student;
import circa.service.BookSort;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JTextField;

public class CatalogPanel extends RefreshablePanel {
    private static final int CARD_WIDTH = 220;
    private static final int EXPAND_HEIGHT = 640;
    private static final int GAP = 10;
    private static final int MAX_COLUMNS = 8;
    private static final String ALL_CATEGORIES = "All Categories";

    private final Student student;
    private final StudentController controller;
    private final JTextField searchField = new JTextField();
    private final JComboBox<String> categoryBox = new JComboBox<>();
    private final JComboBox<BookSort> sortBox = new JComboBox<>(BookSort.values());
    private final JPanel cardGrid = new JPanel(new GridLayout(1, 4, GAP, GAP));
    private final JPanel pagination = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 5));
    private final DateRangeBar releaseFilter = new DateRangeBar("Release date", () -> runSearch(true));
    private final PerformanceLabel performance = new PerformanceLabel();
    private Book[] results = new Book[0];
    private int page = 1;
    private int pageSize = 4;
    private int columns = 4;
    private boolean expanded;
    private boolean loading;

    public CatalogPanel(Student student, StudentController controller) {
        this.student = student;
        this.controller = controller;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton searchButton = new JButton("Search");
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        controls.add(categoryBox);
        controls.add(sortBox);
        controls.add(searchButton);
        JPanel toolbar = new JPanel(new BorderLayout(10, 0));
        toolbar.add(searchField, BorderLayout.CENTER);
        toolbar.add(controls, BorderLayout.EAST);

        JPanel north = new JPanel(new BorderLayout(5, 5));
        north.add(toolbar, BorderLayout.NORTH);
        north.add(releaseFilter, BorderLayout.SOUTH);

        add(north, BorderLayout.NORTH);
        add(cardGrid, BorderLayout.CENTER);
        cardGrid.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                fitGrid();
            }
        });
        JPanel south = new JPanel(new BorderLayout(0, 5));
        south.add(pagination, BorderLayout.CENTER);
        south.add(performance, BorderLayout.SOUTH);
        add(south, BorderLayout.SOUTH);

        searchButton.addActionListener(e -> runSearch(true));
        searchField.addActionListener(e -> runSearch(true));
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
    }

    private void fitGrid() {
        if (cardGrid.getWidth() <= 0 || cardGrid.getHeight() <= 0) {
            return;
        }
        int newColumns = Math.min(MAX_COLUMNS, Math.max(1, (cardGrid.getWidth() + GAP) / (CARD_WIDTH + GAP)));
        boolean newExpanded = cardGrid.getHeight() >= EXPAND_HEIGHT;
        if (newColumns == columns && newExpanded == expanded) {
            return;
        }
        int firstIndex = (page - 1) * pageSize;
        columns = newColumns;
        expanded = newExpanded;
        pageSize = columns;
        page = firstIndex / pageSize + 1;
        cardGrid.setLayout(new GridLayout(1, columns, GAP, GAP));
        renderPage();
    }

    private int totalPages() {
        return Math.max(1, (results.length + pageSize - 1) / pageSize);
    }

    private void renderPage() {
        page = Math.min(Math.max(page, 1), totalPages());
        cardGrid.removeAll();
        int start = (page - 1) * pageSize;
        for (int i = 0; i < pageSize; i++) {
            int index = start + i;
            if (index < results.length) {
                Book book = results[index];
                CatalogCardPanel card = new CatalogCardPanel(book, e -> BookCardPanel.showDetails(this, book), e -> borrow(book));
                card.setSynopsisVisible(expanded);
                cardGrid.add(card);
            } else {
                cardGrid.add(new JPanel());
            }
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
}
