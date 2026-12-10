package circa.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.GridLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;

/** A button that opens a calendar. The date can only be picked, never typed as a whole. */
public class DatePicker extends JButton {
    private static final Color SELECTED = new Color(0xFFD95A);
    private static final String EMPTY_TEXT = "Select date";

    private final Runnable onPick;
    private LocalDate date;
    private LocalDate earliest;
    private LocalDate latest;
    private YearMonth shown;
    private JPopupMenu popup;

    public DatePicker(Runnable onPick) {
        super(EMPTY_TEXT);
        this.onPick = onPick;
        setIcon(new CalendarIcon());
        addActionListener(e -> open());
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate value) {
        date = value;
        setText(value == null ? EMPTY_TEXT : Formats.date(value));
    }

    /** Days outside these limits are greyed out. Either one may be null. */
    public void setLimits(LocalDate earliest, LocalDate latest) {
        this.earliest = earliest;
        this.latest = latest;
    }

    private void open() {
        LocalDate start = date;
        if (start == null) {
            start = earliest != null ? earliest : latest != null ? latest : LocalDate.now();
        }
        shown = YearMonth.from(start);
        popup = new JPopupMenu();
        draw();
        popup.show(this, 0, getHeight());
    }

    private void draw() {
        JButton previous = small("<");
        JButton next = small(">");
        previous.addActionListener(e -> show(shown.minusMonths(1)));
        next.addActionListener(e -> show(shown.plusMonths(1)));

        JSpinner year = new JSpinner(new SpinnerNumberModel(shown.getYear(), 1, 9999, 1));
        year.setEditor(new JSpinner.NumberEditor(year, "#"));
        year.addChangeListener(e -> show(shown.withYear((Integer) year.getValue())));

        JPanel title = new JPanel();
        title.add(new JLabel(shown.getMonth().getDisplayName(TextStyle.FULL, Locale.US)));
        title.add(year);

        JPanel header = new JPanel(new BorderLayout());
        header.add(previous, BorderLayout.WEST);
        header.add(title, BorderLayout.CENTER);
        header.add(next, BorderLayout.EAST);

        JPanel days = new JPanel(new GridLayout(0, 7, 2, 2));
        for (String name : new String[]{"Su", "Mo", "Tu", "We", "Th", "Fr", "Sa"}) {
            days.add(new JLabel(name, SwingConstants.CENTER));
        }
        int offset = shown.atDay(1).getDayOfWeek().getValue() % 7;
        for (int cell = 0; cell < 42; cell++) {
            int day = cell - offset + 1;
            if (day < 1 || day > shown.lengthOfMonth()) {
                days.add(new JLabel());
                continue;
            }
            LocalDate value = shown.atDay(day);
            JButton button = small(String.valueOf(day));
            button.setEnabled(allowed(value));
            if (value.equals(date)) {
                button.setContentAreaFilled(false);
                button.setOpaque(true);
                button.setBackground(SELECTED);
            }
            button.addActionListener(e -> pick(value));
            days.add(button);
        }

        JButton today = new JButton("Today");
        today.setEnabled(allowed(LocalDate.now()));
        today.addActionListener(e -> pick(LocalDate.now()));
        JPanel footer = new JPanel();
        footer.add(today);

        JPanel calendar = new JPanel(new BorderLayout(0, 6));
        calendar.setBorder(BorderFactory.createEmptyBorder(8, 8, 4, 8));
        calendar.add(header, BorderLayout.NORTH);
        calendar.add(days, BorderLayout.CENTER);
        calendar.add(footer, BorderLayout.SOUTH);

        popup.removeAll();
        popup.add(calendar);
        popup.revalidate();
        popup.repaint();
    }

    private void show(YearMonth month) {
        shown = month;
        draw();
        popup.pack();
    }

    private boolean allowed(LocalDate value) {
        return (earliest == null || !value.isBefore(earliest)) && (latest == null || !value.isAfter(latest));
    }

    private void pick(LocalDate value) {
        popup.setVisible(false);
        setDate(value);
        onPick.run();
    }

    private static JButton small(String text) {
        JButton button = new JButton(text);
        button.setMargin(new Insets(2, 4, 2, 4));
        return button;
    }

    private static final class CalendarIcon implements Icon {
        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            g.setColor(Color.DARK_GRAY);
            g.drawRect(x, y + 2, 13, 11);
            g.fillRect(x, y + 2, 14, 4);
            g.fillRect(x + 3, y, 2, 3);
            g.fillRect(x + 9, y, 2, 3);
            for (int column = 0; column < 3; column++) {
                g.fillRect(x + 3 + column * 3, y + 8, 2, 2);
            }
        }

        @Override
        public int getIconWidth() {
            return 14;
        }

        @Override
        public int getIconHeight() {
            return 14;
        }
    }
}