package circa.view;

<<<<<<< HEAD
import circa.service.DateParser;
import circa.service.LibraryException;
=======
>>>>>>> a821a9f (90% changes)
import java.awt.FlowLayout;
import java.time.LocalDate;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
<<<<<<< HEAD
import javax.swing.JTextField;


public class DateRangeBar extends JPanel {
    private final JTextField fromField = new JTextField(8);
    private final JTextField toField = new JTextField(8);
    private final Runnable onChange;
    private LocalDate from;
    private LocalDate to;
=======

/** "From / to" filter using calendar pickers. The filter applies as soon as a date is picked. */
public class DateRangeBar extends JPanel {
    private final DatePicker fromPicker = new DatePicker(this::changed);
    private final DatePicker toPicker = new DatePicker(this::changed);
    private final Runnable onChange;
>>>>>>> a821a9f (90% changes)

    public DateRangeBar(String caption, Runnable onChange) {
        super(new FlowLayout(FlowLayout.LEFT, 5, 0));
        this.onChange = onChange;
<<<<<<< HEAD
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
=======
        JButton clear = new JButton("Clear");
        add(new JLabel(caption));
        add(new JLabel("from"));
        add(fromPicker);
        add(new JLabel("to"));
        add(toPicker);
        add(clear);
        clear.addActionListener(e -> {
            fromPicker.setDate(null);
            toPicker.setDate(null);
            changed();
        });
    }

    public LocalDate getFrom() {
        return fromPicker.getDate();
    }

    public LocalDate getTo() {
        return toPicker.getDate();
    }

    private void changed() {
        // Keeps "from" from ever being later than "to".
        fromPicker.setLimits(null, toPicker.getDate());
        toPicker.setLimits(fromPicker.getDate(), null);
        onChange.run();
    }
}
>>>>>>> a821a9f (90% changes)
