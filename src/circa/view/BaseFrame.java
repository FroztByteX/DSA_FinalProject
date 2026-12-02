package circa.view;

import circa.model.Person;
import java.awt.BorderLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

public abstract class BaseFrame extends JFrame {
    private final JPanel northPanel = new JPanel(new BorderLayout());
    private final Runnable onLogout;

    protected BaseFrame(String systemTitle, Person user, int width, int height, Runnable onLogout) {
        super("CIRCA");
        this.onLogout = onLogout;
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                logout();
            }
        });
        setSize(width, height);
        setLocationRelativeTo(null);

        JPanel header = new JPanel(new BorderLayout(10, 0));
        header.add(Widgets.logo(56, 56), BorderLayout.WEST);
        header.add(new JLabel(systemTitle), BorderLayout.CENTER);
        header.add(new JLabel("Hello, " + user.getName()), BorderLayout.EAST);
        northPanel.add(header, BorderLayout.NORTH);
        add(northPanel, BorderLayout.NORTH);
    }

    protected JPanel getNorthPanel() {
        return northPanel;
    }

    protected void logout() {
        if (!Messages.confirm(this, "Are you sure you want to log out?")) {
            return;
        }
        dispose();
        onLogout.run();
    }
}