package circa.view;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableModel;
import javax.swing.table.TableRowSorter;

public final class Widgets {
    private static final String[] LOGO_FOLDERS = {"images", "../images", "CIRCA/images"};
    private static final String[] LOGO_NAMES = {"logo.png", "logo.jpg", "logo.jpeg"};
    private static final String[] DARK_LOGO_NAMES = {"logo_dark.png", "CIRCA_Logo_Dark.png"};
    private static final int SEARCH_DELAY = 250;
    private static boolean warned;

    private Widgets() {
    }

    public static void liveSearch(JTextField field, Runnable search) {
        Timer timer = new Timer(SEARCH_DELAY, e -> search.run());
        timer.setRepeats(false);
        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                timer.restart();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                timer.restart();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                timer.restart();
            }
        });
        field.addActionListener(e -> {
            timer.stop();
            search.run();
        });
    }

    private static ImageIcon loadLogo() {
        if (Theme.isDark()) {
            ImageIcon dark = loadLogo(DARK_LOGO_NAMES);
            if (dark != null) {
                return dark;
            }
        }
        return loadLogo(LOGO_NAMES);
    }

    private static ImageIcon loadLogo(String[] names) {
        for (String folder : LOGO_FOLDERS) {
            for (String name : names) {
                Path file = Paths.get(folder, name);
                if (Files.isRegularFile(file)) {
                    ImageIcon icon = new ImageIcon(file.toString());
                    if (icon.getIconWidth() > 0 && icon.getIconHeight() > 0) {
                        return icon;
                    }
                }
            }
        }
        for (String name : names) {
            java.net.URL url = Widgets.class.getResource("/images/" + name);
            if (url != null) {
                ImageIcon icon = new ImageIcon(url);
                if (icon.getIconWidth() > 0 && icon.getIconHeight() > 0) {
                    return icon;
                }
            }
        }
        return null;
    }

    private static final class LogoLabel extends JLabel implements Themed {
        private final int width;
        private final int height;

        private LogoLabel(int width, int height) {
            super("", SwingConstants.CENTER);
            this.width = width;
            this.height = height;
            fixSize(this, width, height);
            applyTheme();
        }

        @Override
        public void applyTheme() {
            ImageIcon icon = loadLogo();
            if (icon == null) {
                setIcon(null);
                setText("[ logo ]");
                return;
            }
            setText("");
            setIcon(scaledIcon(icon, width, height));
        }
    }

    private static ImageIcon scaledIcon(ImageIcon icon, int width, int height) {
        double scale = Math.min((double) width / icon.getIconWidth(), (double) height / icon.getIconHeight());
        int scaledWidth = Math.max(1, (int) (icon.getIconWidth() * scale));
        int scaledHeight = Math.max(1, (int) (icon.getIconHeight() * scale));
        return new ImageIcon(icon.getImage().getScaledInstance(scaledWidth, scaledHeight, Image.SCALE_SMOOTH));
    }

    public static JLabel logo(int width, int height) {
        ImageIcon icon = loadLogo();
        if (icon == null) {
            String expected = Paths.get("images", "logo.png").toAbsolutePath().toString();
            if (!warned) {
                warned = true;
                System.err.println("CIRCA logo not found. Save it as: " + expected);
            }
            JLabel placeholder = imagePlaceholder(width, height);
            placeholder.setText("[ logo ]");
            placeholder.setToolTipText("Save your logo as: " + expected);
            return placeholder;
        }
        return new LogoLabel(width, height);
    }

    private static void fixSize(JLabel label, int width, int height) {
        Dimension size = new Dimension(width, height);
        label.setPreferredSize(size);
        label.setMinimumSize(size);
        label.setMaximumSize(size);
    }

      
    public static JLabel cover(String path, int width, int height) {
        ImageIcon icon = path.isEmpty() ? null : new ImageIcon(path);
        if (icon == null || icon.getIconWidth() <= 0) {
            return imagePlaceholder(width, height);
        }
        double scale = Math.min((double) width / icon.getIconWidth(), (double) height / icon.getIconHeight());
        Image scaled = icon.getImage().getScaledInstance(Math.max(1, (int) (icon.getIconWidth() * scale)),
                Math.max(1, (int) (icon.getIconHeight() * scale)), Image.SCALE_SMOOTH);
        JLabel label = new JLabel(new ImageIcon(scaled), SwingConstants.CENTER);
        fixSize(label, width, height);
        return label;
    }

    private static final class PlaceholderLabel extends JLabel implements Themed {
        private PlaceholderLabel() {
            super("No picture yet", SwingConstants.CENTER);
            setOpaque(true);
            applyTheme();
        }

        @Override
        public void applyTheme() {
            boolean dark = Theme.isDark();
            setBackground(dark ? new Color(0x262F45) : new Color(0xE6ECF8));
            setForeground(dark ? new Color(0xA9B4D0) : new Color(0x5B6785));
            setBorder(BorderFactory.createDashedBorder(dark ? new Color(0x5C6B90) : new Color(0x9AA8C7), 4, 3));
        }
    }

    public static JLabel imagePlaceholder(int width, int height) {
        JLabel label = new PlaceholderLabel();
        fixSize(label, width, height);
        return label;
    }

    /** Makes every column of the table sortable by clicking its header (numbers, dates and text). */
    public static void sortable(JTable table) {
        TableRowSorter<TableModel> sorter = new TableRowSorter<>(table.getModel());
        for (int column = 0; column < table.getModel().getColumnCount(); column++) {
            sorter.setComparator(column, Widgets::compareCells);
        }
        table.setRowSorter(sorter);
        if (table.getTableHeader() != null) {
            table.getTableHeader().setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
            table.getTableHeader().setToolTipText("Click a column to sort");
        }
    }

    private static int compareCells(Object first, Object second) {
        if (first instanceof Number && second instanceof Number) {
            return Double.compare(((Number) first).doubleValue(), ((Number) second).doubleValue());
        }
        String a = first == null ? "" : first.toString().trim();
        String b = second == null ? "" : second.toString().trim();
        if (a.isEmpty() || b.isEmpty()) {
            return a.isEmpty() == b.isEmpty() ? 0 : a.isEmpty() ? 1 : -1;
        }
        java.time.LocalDate dateA = parseDate(a);
        java.time.LocalDate dateB = parseDate(b);
        if (dateA != null && dateB != null) {
            return dateA.compareTo(dateB);
        }
        return a.compareToIgnoreCase(b);
    }

    private static java.time.LocalDate parseDate(String text) {
        if (text.length() != 10 || text.charAt(2) != '/') {
            return null;
        }
        try {
            return java.time.LocalDate.parse(text, java.time.format.DateTimeFormatter.ofPattern("MM/dd/yyyy"));
        } catch (java.time.format.DateTimeParseException e) {
            return null;
        }
    }

    public static JLabel hint(String text) {
        JLabel label = new JLabel(text);
        label.setFont(label.getFont().deriveFont(Font.PLAIN, 13f));
        Theme.tint(label, null, Theme.Role.MUTED);
        return label;
    }

    public static DefaultTableModel readOnlyModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }
}