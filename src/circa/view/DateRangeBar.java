package circa.view;

import java.awt.FlowLayout;
import java.time.LocalDate;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** "From / to" filter using calendar pickers. The filter applies as soon as a date is picked. */
public class DateRangeBar extends JPanel {
    private final DatePicker fromPicker = new DatePicker(this::changed);
    private final DatePicker toPicker = new DatePicker(this::changed);
    private final Runnable onChange;

    public DateRangeBar(String caption, Runnable onChange) {
        super(new FlowLayout(FlowLayout.LEFT, 5, 0));
        this.onChange = onChange;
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
