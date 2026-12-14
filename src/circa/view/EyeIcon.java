package circa.view;

import java.awt.BasicStroke;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import javax.swing.Icon;

public final class EyeIcon implements Icon {
    private static final int SIZE = 22;

    private final boolean open;

    public EyeIcon(boolean open) {
        this.open = open;
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2.translate(x, y);
        g2.setColor(Theme.muted());
        g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        if (open) {
            Path2D eye = new Path2D.Double();
            eye.moveTo(2, 11);
            eye.quadTo(11, 1, 20, 11);
            eye.quadTo(11, 21, 2, 11);
            eye.closePath();
            g2.draw(eye);
            g2.fill(new Ellipse2D.Double(11 - 3.2, 11 - 3.2, 6.4, 6.4));
        } else {
            Path2D lid = new Path2D.Double();
            lid.moveTo(2, 9);
            lid.quadTo(11, 18, 20, 9);
            g2.draw(lid);
            g2.draw(new Line2D.Double(6.0, 13.2, 4.2, 16.0));
            g2.draw(new Line2D.Double(11.0, 15.2, 11.0, 18.6));
            g2.draw(new Line2D.Double(16.0, 13.2, 17.8, 16.0));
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
