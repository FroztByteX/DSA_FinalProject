package circa.view;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class StatCard extends JPanel {
    private static final int ARC = 18;
    private static final int STRIPE = 6;

    private final JLabel valueLabel = new JLabel("0");
    private final JLabel captionLabel;
    private Color accent;

    public StatCard(String caption, Color accent) {
        this.accent = accent;
        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(16, 22, 16, 14));

        valueLabel.setFont(valueLabel.getFont().deriveFont(Font.BOLD, 30f));
        Theme.tint(valueLabel, null, Theme.Role.HEADING);
        captionLabel = new JLabel(caption);
        captionLabel.setFont(captionLabel.getFont().deriveFont(Font.PLAIN, 13f));
        Theme.tint(captionLabel, null, Theme.Role.MUTED);
        valueLabel.setAlignmentX(LEFT_ALIGNMENT);
        captionLabel.setAlignmentX(LEFT_ALIGNMENT);
        add(valueLabel);
        add(javax.swing.Box.createVerticalStrut(2));
        add(captionLabel);
    }

    public void setValue(String value) {
        valueLabel.setText(value);
    }

    public void setAccent(Color accent) {
        this.accent = accent;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth() - 1;
        int h = getHeight() - 1;
        RoundRectangle2D shape = new RoundRectangle2D.Double(0, 0, w, h, ARC, ARC);
        g2.setColor(Theme.surface());
        g2.fill(shape);
        g2.setClip(shape);
        g2.setColor(accent);
        g2.fillRect(0, 0, STRIPE, h + 1);
        g2.setClip(null);
        g2.setColor(Theme.line());
        g2.draw(shape);
        g2.dispose();
    }
}
