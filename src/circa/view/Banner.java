package circa.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class Banner extends JPanel {
    private static final int ARC = 22;
    private static final Color LEFT = new Color(0x1F2A44);
    private static final Color RIGHT = new Color(0x34457A);
    private static final Color MESSAGE = new Color(0xD6DEF2);

    private final JLabel titleLabel = new JLabel();
    private final JLabel messageLabel = new JLabel();

    public Banner() {
        setOpaque(false);
        setLayout(new BorderLayout(18, 0));
        setBorder(BorderFactory.createEmptyBorder(0, 28, 0, 22));
        setPreferredSize(new Dimension(100, 100));

        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 26f));
        messageLabel.setForeground(MESSAGE);
        messageLabel.setFont(messageLabel.getFont().deriveFont(Font.PLAIN, 14f));
        titleLabel.setAlignmentX(LEFT_ALIGNMENT);
        messageLabel.setAlignmentX(LEFT_ALIGNMENT);

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.add(Box.createVerticalGlue());
        text.add(titleLabel);
        text.add(Box.createVerticalStrut(6));
        text.add(messageLabel);
        text.add(Box.createVerticalGlue());

        add(text, BorderLayout.CENTER);
        add(Widgets.logo(100, 100), BorderLayout.EAST);
    }

    public void setTitle(String title) {
        titleLabel.setText(title);
    }

    public void setMessage(String message) {
        messageLabel.setText(message);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        RoundRectangle2D shape = new RoundRectangle2D.Double(0, 0, w - 1, h - 1, ARC, ARC);
        g2.setPaint(new GradientPaint(0, 0, LEFT, w, h, RIGHT));
        g2.fill(shape);
        g2.setClip(shape);

        g2.setColor(new Color(255, 255, 255, 150));
        g2.fill(new Ellipse2D.Double(w * 0.62, h * 0.24, 4, 4));
        g2.fill(new Ellipse2D.Double(w * 0.70, h * 0.68, 3, 3));
        g2.fill(new Ellipse2D.Double(w * 0.78, h * 0.20, 3, 3));
        g2.setColor(new Color(Theme.GOLD.getRed(), Theme.GOLD.getGreen(), Theme.GOLD.getBlue(), 200));
        g2.fill(new Ellipse2D.Double(w * 0.66, h * 0.44, 5, 5));
        g2.fill(new Ellipse2D.Double(w * 0.84, h * 0.76, 4, 4));
        g2.setClip(null);
        g2.dispose();
    }
}
