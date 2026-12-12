package circa.view;

import circa.model.Person;
import circa.structures.MyHashTable;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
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

  
public abstract class BaseFrame extends JFrame implements Navigator, Themed {
    private static final Color SELECTED = new Color(0xFFD95A);
    private static final Color TEXT = Color.WHITE;
    private static final Color BORDER = new Color(0x7F8BAA);
    private static final int SIDEBAR_WIDTH = 230;
    private static final int SIDEBAR_MAX_WIDTH = 320;

    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final JPanel menu = new JPanel();
    private final JPanel sidebar = new JPanel(new BorderLayout());
    private final MyHashTable<String, RefreshablePanel> screens = new MyHashTable<>();
    private final MyHashTable<String, JButton> menuButtons = new MyHashTable<>();
    private final Runnable onLogout;
    private final JButton themeButton = menuButton("");
    private JButton selected;

    protected BaseFrame(String roleName, Person user, int width, int height, Runnable onLogout) {
        super("CIRCA: Library Reservation and Borrowing System - " + roleName);
        this.onLogout = onLogout;
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                logout();
            }
        });
        setMinimumSize(new Dimension(960, 620));
        setSize(width, height);
        setLocationRelativeTo(null);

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
        themeButton.setHorizontalAlignment(SwingConstants.CENTER);
        ThemeIcon.apply(themeButton);
        themeButton.addActionListener(e -> toggleTheme());
        JPanel bottom = column();
        bottom.add(themeButton);
        bottom.add(Box.createVerticalStrut(8));
        bottom.add(logout);
        bottom.setBorder(BorderFactory.createEmptyBorder(0, 12, 12, 12));

        sidebar.setBackground(Theme.sidebar());
        sidebar.setPreferredSize(new Dimension(SIDEBAR_WIDTH, 0));
        sidebar.add(brand, BorderLayout.NORTH);
        sidebar.add(menu, BorderLayout.CENTER);
        sidebar.add(bottom, BorderLayout.SOUTH);

        content.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        add(sidebar, BorderLayout.WEST);
        add(content, BorderLayout.CENTER);

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                fitSidebar();
            }
        });
    }

    private void toggleTheme() {
        Theme.setDark(!Theme.isDark());
        Theme.apply(this);
    }

    @Override
    public void applyTheme() {
        sidebar.setBackground(Theme.sidebar());
        ThemeIcon.apply(themeButton);
        restyleButtons(sidebar);
    }

    private void restyleButtons(Container parent) {
        for (Component child : parent.getComponents()) {
            if (child instanceof JButton) {
                boolean isSelected = child == selected;
                child.setBackground(isSelected ? SELECTED : Theme.sidebar());
                child.setForeground(isSelected ? Theme.sidebar() : TEXT);
            } else if (child instanceof Container) {
                restyleButtons((Container) child);
            }
        }
    }

    private void fitSidebar() {
        int target = Math.min(SIDEBAR_MAX_WIDTH, Math.max(SIDEBAR_WIDTH, getWidth() / 6));
        if (sidebar.getPreferredSize().width != target) {
            sidebar.setPreferredSize(new Dimension(target, 0));
            sidebar.revalidate();
        }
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
        button.setBackground(Theme.sidebar());
        button.setForeground(TEXT);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    private static Border menuBorder(Color color) {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(color),
                BorderFactory.createEmptyBorder(11, 12, 11, 8));
    }

      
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
            selected.setBackground(Theme.sidebar());
            selected.setForeground(TEXT);
        }
        selected = menuButtons.get(screenName);
        selected.setBackground(SELECTED);
        selected.setForeground(Theme.sidebar());
        selected.requestFocusInWindow();
        panel.refresh();
        cards.show(content, screenName);
    }

    protected void logout() {
        if (!Messages.confirm(this, "Are you sure you want to log out?")) {
            return;
        }
        dispose();
        onLogout.run();
    }
}
