package circa.view;

import circa.model.Book;
import java.awt.BorderLayout;
import java.awt.Color;
<<<<<<< HEAD
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class BookCardPanel extends JPanel {
    private final Book book;

    public BookCardPanel(Book book) {
        this.book = book;
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createLineBorder(Color.BLACK));
        add(Widgets.imagePlaceholder(150, 110), BorderLayout.NORTH);
        JPanel info = new JPanel(new GridLayout(0, 1));
        info.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
        addInfo(info);
        add(info, BorderLayout.CENTER);
    }

    protected void addInfo(JPanel info) {
        info.add(new JLabel(book.getTitle()));
        info.add(new JLabel(book.getAuthor()));
    }

    protected Book getBook() {
        return book;
=======
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

/** A book's picture and information. Clicking the card opens the full details. */
public class BookCardPanel extends JPanel {
    public BookCardPanel(Book book) {
        setLayout(new BorderLayout(5, 8));
        setBackground(Color.WHITE);
        setBorder(cardBorder(Theme.LINE));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setToolTipText("Click to see the book details");
        add(Widgets.cover(book.getCoverPath(), 150, 180), BorderLayout.NORTH);

        JPanel info = new JPanel(new GridLayout(0, 1, 0, 4));
        info.setOpaque(false);
        JLabel title = new JLabel(book.getTitle());
        title.setFont(title.getFont().deriveFont(Font.BOLD, 14f));
        info.add(title);
        info.add(new JLabel(book.getAuthor()));
        info.add(new JLabel("Category: " + book.getCategory()));
        info.add(new JLabel("Released: " + released(book)));
        info.add(new JLabel("Status: " + book.getStatus()
                + " (" + book.getAvailableCopies() + "/" + book.getTotalCopies() + ")"));

        // Keeps the lines together under the picture instead of stretching them down the card.
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(info, BorderLayout.NORTH);
        add(top, BorderLayout.CENTER);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                setBorder(cardBorder(Theme.GOLD));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                setBorder(cardBorder(Theme.LINE));
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                showDetails(BookCardPanel.this, book);
            }
        });
    }

    private static javax.swing.border.Border cardBorder(Color color) {
        return BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(color, 2),
                BorderFactory.createEmptyBorder(12, 10, 12, 10));
    }

    private static String released(Book book) {
        return book.getReleaseDate() == null ? "-" : Formats.date(book.getReleaseDate());
    }

    private static String orDash(String value) {
        return value.isEmpty() ? "-" : value;
    }

    public static void showDetails(Component parent, Book book) {
        JTextArea text = new JTextArea("Title: " + book.getTitle()
                + "\nAuthor: " + book.getAuthor()
                + "\nBook ID: " + book.getId()
                + "\nISBN: " + orDash(book.getIsbn())
                + "\nCategory: " + book.getCategory()
                + "\nRelease date: " + released(book)
                + "\nPublisher: " + orDash(book.getPublisher())
                + "\nLanguage: " + orDash(book.getLanguage())
                + "\nPages: " + orDash(book.getPages())
                + "\nCopies available: " + book.getAvailableCopies() + " of " + book.getTotalCopies()
                + "\nStudents in reservation queue: " + book.getReservations().size()
                + "\n\nSynopsis:\n" + orDash(book.getSynopsis()), 16, 34);
        text.setEditable(false);
        text.setLineWrap(true);
        text.setWrapStyleWord(true);
        text.setCaretPosition(0);

        JPanel panel = new JPanel(new BorderLayout(12, 0));
        panel.add(Widgets.cover(book.getCoverPath(), 150, 210), BorderLayout.WEST);
        panel.add(new JScrollPane(text), BorderLayout.CENTER);
        JOptionPane.showMessageDialog(parent, panel, book.getTitle(), JOptionPane.PLAIN_MESSAGE);
>>>>>>> a821a9f (90% changes)
    }
}
