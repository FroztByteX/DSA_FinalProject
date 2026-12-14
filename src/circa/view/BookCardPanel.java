package circa.view;

import circa.model.Book;
import java.awt.BorderLayout;
import java.awt.Color;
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

  
public class BookCardPanel extends JPanel implements Themed {
    private boolean hovered;
    private final JPanel synopsisPanel = new JPanel(new BorderLayout(0, 4));

    public BookCardPanel(Book book) {
        this(book, false);
    }

    public BookCardPanel(Book book, boolean compact) {
        this(book, compact, compact ? 116 : 150, compact ? 140 : 180);
    }

    public BookCardPanel(Book book, boolean compact, int coverWidth, int coverHeight) {
        setLayout(new BorderLayout(5, 8));
        applyTheme();
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setToolTipText("Click to see the book details");
        add(Widgets.cover(book.getCoverPath(), coverWidth, coverHeight), BorderLayout.NORTH);

        JPanel info = new JPanel(new GridLayout(0, 1, 0, 4));
        info.setOpaque(false);
        JLabel title = new JLabel(book.getTitle());
        title.setFont(title.getFont().deriveFont(Font.BOLD, 14f));
        info.add(title);
        info.add(new JLabel(book.getAuthor()));
        info.add(new JLabel("Category: " + book.getCategory()));
        if (!compact) {
            info.add(new JLabel("Released: " + released(book)));
        }
        info.add(new JLabel("Status: " + book.getStatus()
                + " (" + book.getAvailableCopies() + "/" + book.getTotalCopies() + ")"));

        
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(info, BorderLayout.NORTH);
        JLabel synopsisHeading = new JLabel("Synopsis");
        synopsisHeading.setFont(synopsisHeading.getFont().deriveFont(Font.BOLD, 13f));
        JTextArea synopsisText = new JTextArea(orDash(book.getSynopsis()));
        synopsisText.setEditable(false);
        synopsisText.setLineWrap(true);
        synopsisText.setWrapStyleWord(true);
        synopsisText.setOpaque(false);
        synopsisText.setCaretPosition(0);
        JScrollPane synopsisScroll = new JScrollPane(synopsisText);
        synopsisScroll.setBorder(BorderFactory.createEmptyBorder());
        synopsisScroll.setPreferredSize(new java.awt.Dimension(0, 120));
        synopsisScroll.setOpaque(false);
        synopsisScroll.getViewport().setOpaque(false);
        synopsisPanel.setOpaque(false);
        synopsisPanel.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        synopsisPanel.add(synopsisHeading, BorderLayout.NORTH);
        synopsisPanel.add(synopsisScroll, BorderLayout.CENTER);
        synopsisPanel.setVisible(false);
        top.add(synopsisPanel, BorderLayout.CENTER);
        add(top, BorderLayout.CENTER);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hovered = true;
                setBorder(cardBorder(Theme.GOLD));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hovered = false;
                setBorder(cardBorder(Theme.line()));
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                showDetails(BookCardPanel.this, book);
            }
        });
    }

    @Override
    public void applyTheme() {
        setBackground(Theme.surface());
        setBorder(cardBorder(hovered ? Theme.GOLD : Theme.line()));
    }

    public void setSynopsisVisible(boolean visible) {
        synopsisPanel.setVisible(visible);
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
    }
}
