package circa.view;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.UIManager;
import javax.swing.plaf.BorderUIResource;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.basic.BasicButtonUI;

/** Colours and fonts for the whole app. Call install() before creating any window. */
public final class Theme {
    public static final Color NAVY = new Color(0x1F2A44);
    public static final Color GOLD = new Color(0xFFD95A);
    public static final Color PAGE = new Color(0xF3F6FC);
    public static final Color LINE = new Color(0xD5DDEE);

    private Theme() {
    }

    public static void install() {
        FontUIResource font = new FontUIResource("Segoe UI", Font.PLAIN, 13);
        for (String name : new String[]{"Label", "Button", "TextField", "TextArea", "ComboBox", "CheckBox",
                "Table", "TableHeader", "List", "TitledBorder", "PasswordField", "Spinner", "OptionPane"}) {
            UIManager.put(name + ".font", font);
        }
        for (String key : new String[]{"Panel.background", "OptionPane.background", "CheckBox.background",
                "Viewport.background"}) {
            UIManager.put(key, new ColorUIResource(PAGE));
        }
        UIManager.put("ButtonUI", FlatButtonUI.class.getName());
        UIManager.put("Button.background", new ColorUIResource(NAVY));
        UIManager.put("Button.foreground", new ColorUIResource(Color.WHITE));
        UIManager.put("Button.border", new BorderUIResource(BorderFactory.createEmptyBorder(7, 14, 7, 14)));
        UIManager.put("TextField.border", new BorderUIResource(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LINE), BorderFactory.createEmptyBorder(6, 8, 6, 8))));
        UIManager.put("Table.rowHeight", 28);
        UIManager.put("Table.gridColor", new ColorUIResource(LINE));
        UIManager.put("Table.selectionBackground", new ColorUIResource(new Color(0xFFEBA6)));
        UIManager.put("TableHeader.background", new ColorUIResource(new Color(0xDDE6F8)));
        UIManager.put("TitledBorder.border", new BorderUIResource(BorderFactory.createLineBorder(LINE)));
        UIManager.put("TitledBorder.titleColor", new ColorUIResource(NAVY));
    }

    public static class FlatButtonUI extends BasicButtonUI {
        public static FlatButtonUI createUI(JComponent c) {
            return new FlatButtonUI();
        }

        @Override
        protected void paintButtonPressed(Graphics g, AbstractButton b) {
            if (b.isContentAreaFilled()) {
                g.setColor(new Color(0x445479));
                g.fillRect(0, 0, b.getWidth(), b.getHeight());
            }
        }
    }
}
