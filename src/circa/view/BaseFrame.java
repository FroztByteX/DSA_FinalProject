package circa.view;

import circa.model.Person;
import circa.structures.MyHashTable;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public abstract class BaseFrame extends JFrame implements Navigator, Themed {
    private static final Color TEXT = Color.WHITE;
    private static final Color SIDEBAR_MUTED = new Color(0x8F9BBD);
    private static final Color SIDEBAR_LINE = new Color(0x3A4767);
    private static final int SIDEBAR_WIDTH = 240;
    private static final int SIDEBAR_MAX_WIDTH = 320;
    private static final DateTimeFormatter TODAY = DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy");

    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final JPanel menu = new JPanel();
    private final JPanel sidebar = new JPanel(new BorderLayout());
    private final MyHashTable<String, RefreshablePanel> screens = new MyHashTable<>();
    private final MyHashTable<String, String> subtitles = new MyHashTable<>();
    private final MyHashTable<String, NavButton> menuButtons = new MyHashTable<>();
    private final Runnable onLogout;
    private final NavButton themeButton = new NavButton("", true);
    private final JLabel titleLabel = new JLabel();
    private final JLabel subtitleLabel = new JLabel(" ");
    private NavButton selected;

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
        JLabel logo = Widgets.logo(72, 72);
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);
        brand.add(logo);
        brand.add(Box.createVerticalStrut(10));
        brand.add(sidebarLabel("CIRCA", Font.BOLD, 24, TEXT));
        brand.add(sidebarLabel("Library Reservation & Borrowing", Font.PLAIN, 11, SIDEBAR_MUTED));
        brand.add(Box.createVerticalStrut(12));
        brand.add(new RolePill(roleName));
        brand.add(Box.createVerticalStrut(16));
        brand.add(sidebarLabel("SIGNED IN AS", Font.BOLD, 10, SIDEBAR_MUTED));
        brand.add(Box.createVerticalStrut(2));
        brand.add(sidebarLabel(user.getName(), Font.BOLD, 14, TEXT));
        brand.setBorder(BorderFactory.createEmptyBorder(20, 20, 16, 20));

        JPanel brandHolder = new JPanel(new BorderLayout());
        brandHolder.setOpaque(false);
        brandHolder.add(brand, BorderLayout.CENTER);
        brandHolder.add(divider(), BorderLayout.SOUTH);

        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setOpaque(false);
        menu.setBorder(BorderFactory.createEmptyBorder(14, 14, 0, 14));
        menu.add(sidebarLabel("MENU", Font.BOLD, 10, SIDEBAR_MUTED));
        menu.add(Box.createVerticalStrut(8));

        NavButton logout = new NavButton("Logout", true);
        logout.addActionListener(e -> logout());
        themeButton.addActionListener(e -> toggleTheme());
        ThemeIcon.apply(themeButton);
        JPanel bottom = column();
        bottom.add(themeButton);
        bottom.add(Box.createVerticalStrut(8));
        bottom.add(logout);
        bottom.setBorder(BorderFactory.createEmptyBorder(0, 14, 16, 14));

        sidebar.setBackground(Theme.sidebar());
        sidebar.setPreferredSize(new Dimension(SIDEBAR_WIDTH, 0));
        sidebar.add(brandHolder, BorderLayout.NORTH);
        sidebar.add(menu, BorderLayout.CENTER);
        sidebar.add(bottom, BorderLayout.SOUTH);

        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 28f));
        Theme.tint(titleLabel, null, Theme.Role.HEADING);
        subtitleLabel.setFont(subtitleLabel.getFont().deriveFont(Font.PLAIN, 13f));
        Theme.tint(subtitleLabel, null, Theme.Role.MUTED);
        JLabel dateLabel = new JLabel(TODAY.format(LocalDate.now()), SwingConstants.RIGHT);
        dateLabel.setFont(dateLabel.getFont().deriveFont(Font.PLAIN, 13f));
        Theme.tint(dateLabel, null, Theme.Role.MUTED);

        JPanel heading = new JPanel();
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.setOpaque(false);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        subtitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        heading.add(titleLabel);
        heading.add(Box.createVerticalStrut(2));
        heading.add(subtitleLabel);

        JPanel header = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                int y = getHeight() - 2;
                g2.setColor(Theme.line());
                g2.fillRect(0, y, getWidth(), 1);
                g2.setColor(Theme.GOLD);
                g2.fillRect(0, y - 1, 64, 3);
                g2.dispose();
            }
        };
        header.setBorder(BorderFactory.createEmptyBorder(18, 24, 16, 24));
        header.add(heading, BorderLayout.CENTER);
        header.add(dateLabel, BorderLayout.EAST);
        Theme.tint(header, Theme.Role.PAGE, null);

        content.setBorder(BorderFactory.createEmptyBorder(10, 14, 14, 14));
        JPanel main = new JPanel(new BorderLayout());
        main.add(header, BorderLayout.NORTH);
        main.add(content, BorderLayout.CENTER);

        add(sidebar, BorderLayout.WEST);
        add(main, BorderLayout.CENTER);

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
        sidebar.repaint();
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

    private static JLabel sidebarLabel(String text, int style, int size, Color color) {
        JLabel label = new JLabel(text);
        label.setForeground(color);
        label.setFont(label.getFont().deriveFont(style, (float) size));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private static JPanel divider() {
        JPanel line = new JPanel();
        line.setBackground(SIDEBAR_LINE);
        line.setPreferredSize(new Dimension(0, 1));
        return line;
    }

    protected void register(String name, RefreshablePanel panel) {
        register(name, "", panel);
    }

    protected void register(String name, String subtitle, RefreshablePanel panel) {
        screens.put(name, panel);
        subtitles.put(name, subtitle);
        content.add(panel, name);
        Theme.polish(panel);
        NavButton button = new NavButton(name, false);
        button.addActionListener(e -> navigateTo(name));
        menuButtons.put(name, button);
        menu.add(button);
        menu.add(Box.createVerticalStrut(6));
    }

    @Override
    public void navigateTo(String screenName) {
        RefreshablePanel panel = screens.get(screenName);
        if (panel == null) {
            return;
        }
        if (selected != null) {
            selected.setActive(false);
        }
        selected = menuButtons.get(screenName);
        selected.setActive(true);
        titleLabel.setText(screenName);
        String subtitle = subtitles.get(screenName);
        subtitleLabel.setText(subtitle == null || subtitle.isEmpty() ? " " : subtitle);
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

    private static final class RolePill extends JLabel {
        private RolePill(String role) {
            super(role.toUpperCase());
            setForeground(Theme.NAVY);
            setFont(getFont().deriveFont(Font.BOLD, 11f));
            setBorder(BorderFactory.createEmptyBorder(3, 12, 3, 12));
            setAlignmentX(Component.LEFT_ALIGNMENT);
            setOpaque(false);
            setMaximumSize(getPreferredSize());
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Theme.GOLD);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static final class NavButton extends JButton {
        private final boolean outlined;
        private boolean active;
        private boolean hover;

        private NavButton(String text, boolean outlined) {
            super(text);
            this.outlined = outlined;
            setContentAreaFilled(false);
            setOpaque(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setHorizontalAlignment(outlined ? SwingConstants.CENTER : SwingConstants.LEFT);
            setAlignmentX(Component.LEFT_ALIGNMENT);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
            setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 12));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setForeground(TEXT);
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    repaint();
                }
            });
        }

        private void setActive(boolean value) {
            active = value;
            setForeground(value ? Theme.NAVY : TEXT);
            setFont(getFont().deriveFont(value ? Font.BOLD : Font.PLAIN));
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            if (active) {
                g2.setColor(Theme.GOLD);
                g2.fillRoundRect(0, 0, w, h, 14, 14);
            } else if (hover) {
                g2.setColor(Theme.navHover());
                g2.fillRoundRect(0, 0, w, h, 14, 14);
            }
            if (outlined && !active) {
                g2.setColor(hover ? SIDEBAR_MUTED : SIDEBAR_LINE);
                g2.drawRoundRect(0, 0, w - 1, h - 1, 14, 14);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
