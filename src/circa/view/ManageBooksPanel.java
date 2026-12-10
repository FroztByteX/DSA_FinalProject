package circa.view;

import circa.controller.AdminController;
import circa.controller.Result;
import circa.model.Book;
import circa.service.BookSort;
import circa.service.DateParser;
import circa.service.LibraryException;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.LocalDate;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

public class ManageBooksPanel extends RefreshablePanel {
    private final AdminController controller;
    private final JTextField searchField = new JTextField();
    private final JComboBox<BookSort> sortBox = new JComboBox<>(BookSort.values());
    private final DefaultTableModel model =
            Widgets.readOnlyModel("Book ID", "Title", "Author", "Category", "Release Date", "Copies", "Status");
    private final JTable table = new JTable(model);
    private final DateRangeBar releaseFilter = new DateRangeBar("Release date", this::refresh);
    private Book[] rows = new Book[0];

    public ManageBooksPanel(AdminController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton searchButton = new JButton("Search");
        JButton addButton = new JButton("+ Add Book");
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        controls.add(new JLabel("Sort by:"));
        controls.add(sortBox);
        controls.add(searchButton);
        controls.add(addButton);
        JPanel toolbar = new JPanel(new BorderLayout(10, 0));
        toolbar.add(searchField, BorderLayout.CENTER);
        toolbar.add(controls, BorderLayout.EAST);

        JPanel north = new JPanel(new BorderLayout(5, 10));
        north.add(new JLabel("Manage Books - Inventory"), BorderLayout.NORTH);
        north.add(toolbar, BorderLayout.CENTER);
        north.add(releaseFilter, BorderLayout.SOUTH);

<<<<<<< HEAD
        JButton editButton = new JButton("Edit");
        JButton deleteButton = new JButton("Delete");
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
=======
        JButton trackButton = new JButton("Track Book");
        JButton editButton = new JButton("Edit");
        JButton deleteButton = new JButton("Delete");
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.add(trackButton);
>>>>>>> a821a9f (90% changes)
        actions.add(editButton);
        actions.add(deleteButton);

        add(north, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(actions, BorderLayout.SOUTH);

        searchButton.addActionListener(e -> refresh());
        searchField.addActionListener(e -> refresh());
        sortBox.addActionListener(e -> refresh());
        addButton.addActionListener(e -> addBook());
<<<<<<< HEAD
=======
        trackButton.addActionListener(e -> {
            Book book = selectedBook();
            if (book != null) {
                track(book.getId());
            }
        });
>>>>>>> a821a9f (90% changes)
        editButton.addActionListener(e -> editBook());
        deleteButton.addActionListener(e -> deleteBook());
    }

    private Book selectedBook() {
        int row = table.getSelectedRow();
        if (row < 0) {
            Messages.info(this, "Select a book first.");
            return null;
        }
        return rows[row];
    }

    private void addBook() {
        BookFormDialog dialog = new BookFormDialog(SwingUtilities.getWindowAncestor(this), null);
        dialog.setVisible(true);
        if (dialog.isConfirmed()) {
            submit(dialog, true);
        }
    }

    private void editBook() {
        Book book = selectedBook();
        if (book == null) {
            return;
        }
        BookFormDialog dialog = new BookFormDialog(SwingUtilities.getWindowAncestor(this), book);
        dialog.setVisible(true);
        if (dialog.isConfirmed()) {
            submit(dialog, false);
        }
    }

    private void submit(BookFormDialog dialog, boolean isNew) {
        int copies;
        try {
            copies = Integer.parseInt(dialog.getCopiesText().trim());
        } catch (NumberFormatException e) {
            Messages.info(this, "Copies must be a whole number.");
            return;
        }
        LocalDate releaseDate;
        try {
            releaseDate = DateParser.parseDate(dialog.getReleaseDateText());
        } catch (LibraryException e) {
            Messages.info(this, "Release date: " + e.getMessage());
            return;
        }
        Result<Void> result = isNew
                ? controller.addBook(dialog.getBookId(), dialog.getBookTitle(), dialog.getAuthor(),
                        dialog.getIsbn(), dialog.getCategory(), copies, releaseDate)
                : controller.updateBook(dialog.getBookId(), dialog.getBookTitle(), dialog.getAuthor(),
                        dialog.getIsbn(), dialog.getCategory(), copies, releaseDate);
<<<<<<< HEAD
        Messages.show(this, result);
        refresh();
=======
        if (result.isSuccess()) {
            controller.setMoreDetails(dialog.getBookId(), dialog.getSynopsis(), dialog.getPublisher(),
                    dialog.getLanguage(), dialog.getPages());
            if (dialog.getChosenCover() != null) {
                Result<Void> cover = controller.setCover(dialog.getBookId(), dialog.getChosenCover());
                if (!cover.isSuccess()) {
                    Messages.show(this, cover);
                }
            }
        }
        Messages.show(this, result);
        refresh();
        if (result.isSuccess() && isNew) {
            track(dialog.getBookId());
        }
    }

    private void track(String bookId) {
        new BookTrackerDialog(SwingUtilities.getWindowAncestor(this), controller, bookId).setVisible(true);
>>>>>>> a821a9f (90% changes)
    }

    private void deleteBook() {
        Book book = selectedBook();
        if (book == null || !Messages.confirm(this, "Delete \"" + book.getTitle() + "\"?")) {
            return;
        }
        Messages.show(this, controller.deleteBook(book.getId()));
        refresh();
    }

    @Override
    public void refresh() {
        rows = controller.searchInventory(searchField.getText(), (BookSort) sortBox.getSelectedItem(),
                releaseFilter.getFrom(), releaseFilter.getTo());
        model.setRowCount(0);
        for (Book book : rows) {
            model.addRow(new Object[]{book.getId(), book.getTitle(), book.getAuthor(), book.getCategory(),
                    book.getReleaseDate() == null ? "-" : Formats.date(book.getReleaseDate()),
                    book.getAvailableCopies() + "/" + book.getTotalCopies(), book.getStatus()});
        }
    }
}
