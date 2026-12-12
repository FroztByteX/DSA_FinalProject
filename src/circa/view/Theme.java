package circa.view;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Window;
import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.plaf.BorderUIResource;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.basic.BasicButtonUI;

public final class Theme {
    public static final Color GOLD = new Color(0xFFD95A);
    private static final String BACKGROUND_ROLE = "circa.background";
    private static final String FOREGROUND_ROLE = "circa.foreground";

    private static boolean dark;

    public enum Role {
        PAGE, SURFACE, HEADING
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
                "Table", "TableHeader", "List", "TitledBorder", "PasswordField", "Spinner", "OptionPane"}) {
            UIManager.put(name + ".font", font);
        }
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
        UIManager.put("Button.disabledText", new ColorUIResource(dark ? new Color(0x8A94B0) : new Color(0x9AA3BA)));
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

    private static void restyle(Component component) {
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
        protected void paintButtonPressed(Graphics g, AbstractButton b) {
            if (b.isContentAreaFilled()) {
                g.setColor(buttonPressed());
                g.fillRect(0, 0, b.getWidth(), b.getHeight());
            }
        }
    }
}
