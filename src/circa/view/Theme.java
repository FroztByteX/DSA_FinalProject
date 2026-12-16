package circa.view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Window;
import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JList;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.plaf.BorderUIResource;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicGraphicsUtils;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;

public final class Theme {
    public static final Color GOLD = new Color(0xFFD95A);
    public static final Color NAVY = new Color(0x1F2A44);
    public static final Color SKY = new Color(0x5B8DEF);
    public static final Color ALERT = new Color(0xE5484D);
    public static final Color AMBER = new Color(0xF59E0B);
    public static final Color VIOLET = new Color(0x8B7FD9);
    public static final Color APPROVE = new Color(0x1B7F46);
    public static final Color REJECT = new Color(0xC62828);
    private static final String BACKGROUND_ROLE = "circa.background";
    private static final String FOREGROUND_ROLE = "circa.foreground";

    private static boolean dark;

    public enum Role {
        PAGE, SURFACE, HEADING, MUTED
    }

    private Theme() {
    }

    public static boolean isDark() {
        return dark;
    }

    public static void setDark(boolean value) {
        dark = value;
    }

    public static Color page() {
        return dark ? new Color(0x12161F) : new Color(0xF3F6FC);
    }

    public static Color surface() {
        return dark ? new Color(0x1C2333) : Color.WHITE;
    }

    public static Color line() {
        return dark ? new Color(0x37446A) : new Color(0xD5DDEE);
    }

    public static Color heading() {
        return dark ? new Color(0xF1F4FC) : new Color(0x1F2A44);
    }

    public static Color body() {
        return dark ? new Color(0xD9DFEE) : new Color(0x1B2236);
    }

    public static Color muted() {
        return dark ? new Color(0x9AA6C4) : new Color(0x5B6785);
    }

    public static Color stripe() {
        return dark ? new Color(0x212B42) : new Color(0xF6F8FD);
    }

    public static Color navHover() {
        return dark ? new Color(0x1B2438) : new Color(0x2C3A5C);
    }

    public static Color sidebar() {
        return dark ? new Color(0x0C111C) : new Color(0x1F2A44);
    }

    public static Color button() {
        return dark ? new Color(0x35466F) : new Color(0x1F2A44);
    }

    public static Color buttonPressed() {
        return dark ? new Color(0x4C5F91) : new Color(0x445479);
    }

    public static Color selectionBackground() {
        return dark ? new Color(0x6B5A1C) : new Color(0xFFEBA6);
    }

    public static Color tableHeader() {
        return dark ? new Color(0x26304A) : new Color(0xDDE6F8);
    }

    public static void install() {
        FontUIResource font = new FontUIResource("Segoe UI", Font.PLAIN, 13);
        for (String name : new String[]{"Label", "Button", "TextField", "TextArea", "ComboBox", "CheckBox",
                "Table", "TableHeader", "List", "PasswordField", "Spinner", "OptionPane"}) {
            UIManager.put(name + ".font", font);
        }
        UIManager.put("TitledBorder.font", new FontUIResource("Segoe UI", Font.BOLD, 13));
        Color page = page();
        Color surface = surface();
        Color body = body();
        Color line = line();
        for (String key : new String[]{"Panel.background", "OptionPane.background", "CheckBox.background",
                "Viewport.background", "ScrollPane.background", "RadioButton.background", "Spinner.background"}) {
            UIManager.put(key, new ColorUIResource(page));
        }
        for (String name : new String[]{"Label", "CheckBox", "RadioButton", "OptionPane", "TitledBorder"}) {
            UIManager.put(name + ".foreground", new ColorUIResource(body));
        }
        UIManager.put("OptionPane.messageForeground", new ColorUIResource(body));
        UIManager.put("TitledBorder.titleColor", new ColorUIResource(heading()));
        UIManager.put("TitledBorder.border", new BorderUIResource(BorderFactory.createLineBorder(line)));

        UIManager.put("ButtonUI", FlatButtonUI.class.getName());
        UIManager.put("Button.background", new ColorUIResource(button()));
        UIManager.put("Button.foreground", new ColorUIResource(Color.WHITE));
        UIManager.put("Button.disabledText", new ColorUIResource(dark ? new Color(0x8A94B0) : new Color(0x6B7694)));
        UIManager.put("Button.border", new BorderUIResource(BorderFactory.createEmptyBorder(7, 14, 7, 14)));

        for (String name : new String[]{"TextField", "PasswordField", "TextArea", "FormattedTextField", "Spinner.editor"}) {
            UIManager.put(name + ".background", new ColorUIResource(surface));
            UIManager.put(name + ".foreground", new ColorUIResource(body));
            UIManager.put(name + ".caretForeground", new ColorUIResource(body));
            UIManager.put(name + ".inactiveForeground", new ColorUIResource(body));
            UIManager.put(name + ".selectionBackground", new ColorUIResource(selectionBackground()));
            UIManager.put(name + ".selectionForeground", new ColorUIResource(dark ? Color.WHITE : Color.BLACK));
        }
        UIManager.put("TextField.border", new BorderUIResource(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(line), BorderFactory.createEmptyBorder(6, 8, 6, 8))));
        UIManager.put("PasswordField.border", UIManager.get("TextField.border"));

        UIManager.put("ComboBoxUI", FlatComboUI.class.getName());
        UIManager.put("ComboBox.border", new BorderUIResource(BorderFactory.createLineBorder(line)));
        UIManager.put("ComboBox.background", new ColorUIResource(surface));
        UIManager.put("ComboBox.foreground", new ColorUIResource(body));
        UIManager.put("ComboBox.selectionBackground", new ColorUIResource(selectionBackground()));
        UIManager.put("ComboBox.selectionForeground", new ColorUIResource(dark ? Color.WHITE : Color.BLACK));
        UIManager.put("ComboBox.buttonBackground", new ColorUIResource(dark ? new Color(0x9AA8C7) : new Color(0xDDE6F8)));
        UIManager.put("List.background", new ColorUIResource(surface));
        UIManager.put("List.foreground", new ColorUIResource(body));
        UIManager.put("List.selectionBackground", new ColorUIResource(selectionBackground()));
        UIManager.put("List.selectionForeground", new ColorUIResource(dark ? Color.WHITE : Color.BLACK));

        UIManager.put("Table.rowHeight", 28);
        UIManager.put("Table.background", new ColorUIResource(surface));
        UIManager.put("Table.foreground", new ColorUIResource(body));
        UIManager.put("Table.gridColor", new ColorUIResource(line));
        UIManager.put("Table.selectionBackground", new ColorUIResource(selectionBackground()));
        UIManager.put("Table.selectionForeground", new ColorUIResource(dark ? Color.WHITE : Color.BLACK));
        UIManager.put("TableHeader.background", new ColorUIResource(tableHeader()));
        UIManager.put("TableHeader.foreground", new ColorUIResource(heading()));

        UIManager.put("ScrollPane.border", new BorderUIResource(BorderFactory.createLineBorder(line)));
        UIManager.put("Table.scrollPaneBorder", new BorderUIResource(BorderFactory.createLineBorder(line)));
        UIManager.put("TableHeader.cellBorder", new BorderUIResource(BorderFactory.createLineBorder(line)));
        UIManager.put("Separator.foreground", new ColorUIResource(line));
        UIManager.put("Separator.background", new ColorUIResource(page));
        UIManager.put("ToolTip.background", new ColorUIResource(surface));
        UIManager.put("ToolTip.foreground", new ColorUIResource(body));
        UIManager.put("ScrollBar.background", new ColorUIResource(page));
        UIManager.put("ScrollBar.track", new ColorUIResource(dark ? new Color(0x1C2333) : new Color(0xE6ECF8)));
        UIManager.put("ScrollBar.thumb", new ColorUIResource(dark ? new Color(0x4A5878) : new Color(0xB8C3DE)));
        UIManager.put("ScrollBar.thumbShadow", new ColorUIResource(dark ? new Color(0x37446A) : new Color(0x9AA8C7)));
        UIManager.put("ScrollBar.thumbHighlight", new ColorUIResource(dark ? new Color(0x5C6B90) : new Color(0xD5DDEE)));
        UIManager.put("ScrollBar.trackHighlight", new ColorUIResource(dark ? new Color(0x26304A) : new Color(0xD5DDEE)));
    }

    public static void apply(Window window) {
        install();
        SwingUtilities.updateComponentTreeUI(window);
        restyle(window);
        window.invalidate();
        window.validate();
        window.repaint();
    }

    public static void tint(JComponent component, Role background, Role foreground) {
        if (background != null) {
            component.putClientProperty(BACKGROUND_ROLE, background);
        }
        if (foreground != null) {
            component.putClientProperty(FOREGROUND_ROLE, foreground);
        }
        paint(component);
    }

    private static Color colorOf(Role role) {
        switch (role) {
            case PAGE:
                return page();
            case SURFACE:
                return surface();
            case MUTED:
                return muted();
            default:
                return heading();
        }
    }

    private static void paint(JComponent component) {
        Object background = component.getClientProperty(BACKGROUND_ROLE);
        if (background instanceof Role) {
            component.setBackground(colorOf((Role) background));
        }
        Object foreground = component.getClientProperty(FOREGROUND_ROLE);
        if (foreground instanceof Role) {
            component.setForeground(colorOf((Role) foreground));
        }
    }

    public static void polish(Component component) {
        if (component instanceof JTable) {
            styleTable((JTable) component);
        } else if (component instanceof JScrollPane) {
            styleScroll((JScrollPane) component);
        }
        if (component instanceof Container) {
            for (Component child : ((Container) component).getComponents()) {
                polish(child);
            }
        }
    }

    private static void styleTable(JTable table) {
        table.setRowHeight(34);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setGridColor(line());
        table.setFillsViewportHeight(true);
        table.setFocusable(true);
        TableCellRenderer cells = new RowRenderer();
        table.setDefaultRenderer(Object.class, cells);
        table.setDefaultRenderer(Number.class, cells);
        JTableHeader header = table.getTableHeader();
        for (int i = 0; i < table.getColumnCount(); i++) {
            String name = String.valueOf(table.getColumnName(i));
            boolean wide = name.equals("Title") || name.equals("Book") || name.equals("Book Title")
                    || name.equals("Purpose") || name.equals("Librarian's Note") || name.equals("Details");
            table.getColumnModel().getColumn(i).setPreferredWidth(wide ? 240 : 110);
        }
        if (header != null) {
            header.setDefaultRenderer(new HeaderRenderer());
            header.setPreferredSize(new Dimension(0, 38));
            header.setReorderingAllowed(false);
        }
        table.repaint();
    }

    private static void styleScroll(JScrollPane scroll) {
        Component view = scroll.getViewport().getView();
        if (view instanceof JTable || view instanceof JList) {
            scroll.setBorder(BorderFactory.createLineBorder(line()));
            scroll.getViewport().setBackground(surface());
        }
    }

    private static void restyle(Component component) {
        if (component instanceof JTable) {
            styleTable((JTable) component);
        } else if (component instanceof JScrollPane) {
            styleScroll((JScrollPane) component);
        }
        if (component instanceof JComponent) {
            paint((JComponent) component);
        }
        if (component instanceof Themed) {
            ((Themed) component).applyTheme();
        }
        if (component instanceof Container) {
            for (Component child : ((Container) component).getComponents()) {
                restyle(child);
            }
        }
    }

    public static class FlatButtonUI extends BasicButtonUI {
        public static FlatButtonUI createUI(JComponent c) {
            return new FlatButtonUI();
        }

        @Override
        public void update(Graphics g, JComponent c) {
            if (c.isOpaque() && !c.isEnabled() && c instanceof AbstractButton
                    && ((AbstractButton) c).isContentAreaFilled()) {
                g.setColor(dark ? new Color(0x2A3350) : new Color(0xC9D2E6));
                g.fillRect(0, 0, c.getWidth(), c.getHeight());
                paint(g, c);
            } else {
                super.update(g, c);
            }
        }

        @Override
        protected void paintText(Graphics g, JComponent c, Rectangle textRect, String text) {
            AbstractButton b = (AbstractButton) c;
            g.setFont(b.getFont());
            FontMetrics metrics = g.getFontMetrics();
            g.setColor(b.getModel().isEnabled() ? b.getForeground() : UIManager.getColor("Button.disabledText"));
            BasicGraphicsUtils.drawStringUnderlineCharAt(g, text, b.getDisplayedMnemonicIndex(),
                    textRect.x + getTextShiftOffset(), textRect.y + metrics.getAscent() + getTextShiftOffset());
        }

        @Override
        protected void paintButtonPressed(Graphics g, AbstractButton b) {
            if (b.isContentAreaFilled()) {
                Color base = b.getBackground();
                g.setColor(base instanceof javax.swing.plaf.UIResource ? buttonPressed() : base.darker());
                g.fillRect(0, 0, b.getWidth(), b.getHeight());
            }
        }
    }

    private static final class RowRenderer extends DefaultTableCellRenderer {
        @Override
        public java.awt.Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                                boolean focused, int row, int column) {
            super.getTableCellRendererComponent(table, value, selected, false, row, column);
            setHorizontalAlignment(SwingConstants.LEFT);
            setOpaque(true);
            if (selected) {
                setBackground(selectionBackground());
                setForeground(dark ? Color.WHITE : NAVY);
            } else {
                setBackground(row % 2 == 0 ? surface() : stripe());
                setForeground(body());
            }
            setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 8));
            return this;
        }
    }

    private static final class HeaderRenderer extends DefaultTableCellRenderer {
        @Override
        public java.awt.Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                                boolean focused, int row, int column) {
            super.getTableCellRendererComponent(table, value, false, false, row, column);
            String text = value == null ? "" : value.toString();
            if (table.getRowSorter() != null) {
                int modelColumn = table.convertColumnIndexToModel(column);
                for (javax.swing.RowSorter.SortKey key : table.getRowSorter().getSortKeys()) {
                    if (key.getColumn() == modelColumn && key.getSortOrder() != javax.swing.SortOrder.UNSORTED) {
                        text += key.getSortOrder() == javax.swing.SortOrder.ASCENDING ? "  \u25B2" : "  \u25BC";
                    }
                }
            }
            setText(text);
            setHorizontalAlignment(SwingConstants.LEFT);
            setOpaque(true);
            setBackground(tableHeader());
            setForeground(heading());
            setFont(getFont().deriveFont(Font.BOLD, 13f));
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 3, 0, GOLD),
                    BorderFactory.createEmptyBorder(0, 12, 0, 8)));
            return this;
        }
    }

    public static class FlatComboUI extends BasicComboBoxUI {
        public static ComponentUI createUI(JComponent c) {
            return new FlatComboUI();
        }

        @Override
        public Dimension getPreferredSize(JComponent c) {
            Dimension size = super.getPreferredSize(c);
            size.height = Math.max(size.height, 32);
            return size;
        }

        @Override
        protected JButton createArrowButton() {
            JButton button = new JButton() {
                @Override
                public void paint(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(surface());
                    g2.fillRect(0, 0, getWidth(), getHeight());
                    g2.setColor(heading());
                    g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    int cx = getWidth() / 2;
                    int cy = getHeight() / 2;
                    g2.drawLine(cx - 4, cy - 2, cx, cy + 2);
                    g2.drawLine(cx, cy + 2, cx + 4, cy - 2);
                    g2.dispose();
                }
            };
            button.setBorder(BorderFactory.createEmptyBorder());
            button.setFocusable(false);
            button.setContentAreaFilled(false);
            return button;
        }
    }
}
