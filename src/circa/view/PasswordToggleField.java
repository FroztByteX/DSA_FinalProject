package circa.view;

import java.awt.BorderLayout;
import java.awt.Cursor;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JPasswordField;

public class PasswordToggleField extends JPanel implements Themed {
    private final JPasswordField field;
    private final JButton toggle = new JButton();
    private final char hiddenEchoChar;
    private boolean visible;

    public PasswordToggleField(JPasswordField field) {
        super(new BorderLayout());
        this.field = field;
        this.hiddenEchoChar = field.getEchoChar() == 0 ? '\u2022' : field.getEchoChar();

        field.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 4));
        field.setOpaque(false);

        toggle.setContentAreaFilled(false);
        toggle.setOpaque(false);
        toggle.setBorderPainted(false);
        toggle.setFocusPainted(false);
        toggle.setFocusable(false);
        toggle.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 10));
        toggle.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        toggle.addActionListener(e -> {
            visible = !visible;
            refresh();
            field.requestFocusInWindow();
        });

        add(field, BorderLayout.CENTER);
        add(toggle, BorderLayout.EAST);
        refresh();
        applyTheme();
    }

    public JPasswordField getField() {
        return field;
    }

    private void refresh() {
        field.setEchoChar(visible ? (char) 0 : hiddenEchoChar);
        toggle.setIcon(new EyeIcon(visible));
        toggle.setToolTipText(visible ? "Hide password" : "Show password");
    }

    @Override
    public void applyTheme() {
        setOpaque(true);
        setBackground(Theme.surface());
        setBorder(BorderFactory.createLineBorder(Theme.line()));
        field.setOpaque(false);
        repaint();
    }
}
