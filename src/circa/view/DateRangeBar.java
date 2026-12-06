package circa.view;

import circa.service.DateParser;
import circa.service.LibraryException;
import java.awt.FlowLayout;
import java.time.LocalDate;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;


public class DateRangeBar extends JPanel {
    private final JTextField fromField = new JTextField(8);
    private final JTextField toField = new JTextField(8);
    private final Runnable onChange;
    private LocalDate from;
    private LocalDate to;

    public DateRangeBar(String caption, Runnable onChange) {
        super(new FlowLayout(FlowLayout.LEFT, 5, 0));
        this.onChange = onChange;
        JButton apply = new JButton("Apply");
        JButton clear = new JButton("Clear");
        add(new JLabel(caption));
        add(new JLabel("from"));
        add(fromField);
        add(new JLabel("to"));
        add(toField);
        add(apply);
        add(clear);
        add(new JLabel("(" + DateParser.FORMAT_HINT + " or year)"));

        apply.addActionListener(e -> apply());
        fromField.addActionListener(e -> apply());
        toField.addActionListener(e -> apply());
        clear.addActionListener(e -> clear());
    }

    public LocalDate getFrom() {
        return from;
    }

    public LocalDate getTo() {
        return to;
    }

    private void apply() {
        LocalDate newFrom;
        LocalDate newTo;
        try {
            newFrom = DateParser.parseRangeStart(fromField.getText());
            newTo = DateParser.parseRangeEnd(toField.getText());
        } catch (LibraryException e) {
            Messages.info(this, e.getMessage());
            return;
        }
        if (newFrom != null && newTo != null && newFrom.isAfter(newTo)) {
            Messages.info(this, "The \"from\" date must not be after the \"to\" date.");
            return;
        }
        from = newFrom;
        to = newTo;
        onChange.run();
    }

    private void clear() {
        fromField.setText("");
        toField.setText("");
        from = null;
        to = null;
        onChange.run();
    }
}
