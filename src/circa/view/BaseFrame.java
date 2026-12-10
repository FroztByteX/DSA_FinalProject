package circa.view;

import circa.model.Person;
<<<<<<< HEAD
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
=======
import circa.structures.MyHashTable;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.Border;

/** Window with a sidebar menu on the left and the selected screen on the right. */
public abstract class BaseFrame extends JFrame implements Navigator {
    private static final Color SIDEBAR = new Color(0x1F2A44);
    private static final Color SELECTED = new Color(0xFFD95A);
    private static final Color TEXT = Color.WHITE;
    private static final Color BORDER = new Color(0x7F8BAA);
    private static final int SIDEBAR_WIDTH = 230;

    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final JPanel menu = new JPanel();
    private final MyHashTable<String, RefreshablePanel> screens = new MyHashTable<>();
    private final MyHashTable<String, JButton> menuButtons = new MyHashTable<>();
    private final Runnable onLogout;
    private JButton selected;

    protected BaseFrame(String roleName, Person user, int width, int height, Runnable onLogout) {
        super("CIRCA: Library Reservation and Borrowing System - " + roleName);
>>>>>>> a821a9f (90% changes)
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

<<<<<<< HEAD
        JPanel header = new JPanel(new BorderLayout(10, 0));
        header.add(Widgets.logo(56, 56), BorderLayout.WEST);
        header.add(new JLabel(systemTitle), BorderLayout.CENTER);
        header.add(new JLabel("Hello, " + user.getName()), BorderLayout.EAST);
        northPanel.add(header, BorderLayout.NORTH);
        add(northPanel, BorderLayout.NORTH);
    }

    protected JPanel getNorthPanel() {
        return northPanel;
=======
        JPanel brand = column();
        addLine(brand, Widgets.logo(64, 64));
        brand.add(Box.createVerticalStrut(8));
        addLine(brand, label("CIRCA", Font.BOLD, 20));
        addLine(brand, label(roleName, Font.PLAIN, 12));
        brand.add(Box.createVerticalStrut(12));
        addLine(brand, label("Hello, " + user.getName(), Font.PLAIN, 13));
        brand.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setOpaque(false);
        menu.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));

        JButton logout = menuButton("Logout");
        logout.addActionListener(e -> logout());
        JPanel bottom = column();
        bottom.add(logout);
        bottom.setBorder(BorderFactory.createEmptyBorder(0, 12, 12, 12));

        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(SIDEBAR);
        sidebar.setPreferredSize(new Dimension(SIDEBAR_WIDTH, 0));
        sidebar.add(brand, BorderLayout.NORTH);
        sidebar.add(menu, BorderLayout.CENTER);
        sidebar.add(bottom, BorderLayout.SOUTH);

        content.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        add(sidebar, BorderLayout.WEST);
        add(content, BorderLayout.CENTER);
    }

    private static JPanel column() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        return panel;
    }

    private static JLabel label(String text, int style, int size) {
        JLabel label = new JLabel(text);
        label.setForeground(TEXT);
        label.setFont(label.getFont().deriveFont(style, (float) size));
        return label;
    }

    private static void addLine(JPanel panel, JLabel label) {
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(label);
    }

    private static JButton menuButton(String text) {
        JButton button = new JButton(text);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        button.setBorder(menuBorder(BORDER));
        // The border turns white while the item has keyboard focus.
        button.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                button.setBorder(menuBorder(TEXT));
            }

            @Override
            public void focusLost(FocusEvent e) {
                button.setBorder(menuBorder(BORDER));
            }
        });
        button.setContentAreaFilled(false);
        button.setOpaque(true);
        button.setFocusPainted(false);
        button.setBorderPainted(true);
        button.setBackground(SIDEBAR);
        button.setForeground(TEXT);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    private static Border menuBorder(Color color) {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(color),
                BorderFactory.createEmptyBorder(11, 12, 11, 8));
    }

    /** Adds a screen and its sidebar menu item. */
    protected void register(String name, RefreshablePanel panel) {
        screens.put(name, panel);
        content.add(panel, name);
        JButton button = menuButton(name);
        button.addActionListener(e -> navigateTo(name));
        menuButtons.put(name, button);
        menu.add(button);
        menu.add(Box.createVerticalStrut(8));
    }

    @Override
    public void navigateTo(String screenName) {
        RefreshablePanel panel = screens.get(screenName);
        if (panel == null) {
            return;
        }
        if (selected != null) {
            selected.setBackground(SIDEBAR);
            selected.setForeground(TEXT);
        }
        selected = menuButtons.get(screenName);
        selected.setBackground(SELECTED);
        selected.setForeground(SIDEBAR);
        selected.requestFocusInWindow();
        panel.refresh();
        cards.show(content, screenName);
>>>>>>> a821a9f (90% changes)
    }

    protected void logout() {
        if (!Messages.confirm(this, "Are you sure you want to log out?")) {
            return;
        }
        dispose();
        onLogout.run();
    }
<<<<<<< HEAD
}
=======
}
>>>>>>> a821a9f (90% changes)
