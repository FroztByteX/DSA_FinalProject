package circa.view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import javax.swing.AbstractButton;
import javax.swing.Icon;

public final class ThemeIcon implements Icon {
    private static final int SIZE = 22;
    private static final Color MOON = new Color(0xE8ECF7);

    private final boolean sun;

    private ThemeIcon(boolean sun) {
        this.sun = sun;
    }

    public static void apply(AbstractButton button) {
        boolean dark = Theme.isDark();
        button.setText("");
        button.setIcon(new ThemeIcon(dark));
        button.setToolTipText(dark ? "Light mode" : "Dark mode");
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2.translate(x, y);
        if (sun) {
            double mid = SIZE / 2.0;
            g2.setColor(Theme.GOLD);
            g2.fill(new Ellipse2D.Double(mid - 4.5, mid - 4.5, 9, 9));
            g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            for (int i = 0; i < 8; i++) {
                double angle = Math.PI / 4 * i;
                double cos = Math.cos(angle);
                double sin = Math.sin(angle);
                g2.draw(new Line2D.Double(mid + cos * 7, mid + sin * 7, mid + cos * 10, mid + sin * 10));
            }
        } else {
            Area crescent = new Area(new Ellipse2D.Double(2, 2, 18, 18));
            crescent.subtract(new Area(new Ellipse2D.Double(8, -1, 16, 16)));
            g2.setColor(MOON);
            g2.fill(crescent);
        }
        g2.dispose();
    }

    @Override
    public int getIconWidth() {
        return SIZE;
    }

    @Override
    public int getIconHeight() {
        return SIZE;
    }
}
