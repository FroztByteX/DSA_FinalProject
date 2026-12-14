package circa.view;

import circa.model.Book;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import java.awt.font.TextAttribute;
import java.util.Collections;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;

public class CatalogCardPanel extends BookCardPanel {
    private static final int COVER_WIDTH = 190;
    private static final int COVER_HEIGHT = 270;

    private JButton details;

    public CatalogCardPanel(Book book, ActionListener onDetails, ActionListener onBorrow) {
        // No synopsis on the card (it is in View Details); a larger cover fills the freed space.
        super(book, false, COVER_WIDTH, COVER_HEIGHT);
        JButton borrow = new JButton("Request to Borrow");
        borrow.addActionListener(onBorrow);

        // "View Details" is a plain underlined text link: no background, no border.
        details = new JButton("View Details");
        details.setContentAreaFilled(false);
        details.setOpaque(false);
        details.setBorderPainted(false);
        details.setFocusPainted(false);
        details.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
        details.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        details.setFont(details.getFont().deriveFont(
                Collections.singletonMap(TextAttribute.UNDERLINE, TextAttribute.UNDERLINE_ON)));
        details.addActionListener(onDetails);
        applyTheme();

        // "Request to Borrow" sits on top so it stands out; the details link goes below it.
        JPanel buttons = new JPanel(new GridLayout(2, 1, 5, 2));
        buttons.setOpaque(false);
        buttons.setBorder(BorderFactory.createEmptyBorder(0, 5, 5, 5));
        buttons.add(borrow);
        buttons.add(details);
        add(buttons, BorderLayout.SOUTH);
    }

    @Override
    public void applyTheme() {
        super.applyTheme();
        if (details != null) {
            details.setForeground(Theme.heading());
        }
    }
}
