package circa.view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.HierarchyEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.AbstractAction;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.UIManager;

public class StatCard extends JPanel {
    public enum Icon {
        BOOKS, BOOKMARK, CLOCK, WARNING, HOURGLASS, PERSON
    }

    public enum Tone {
        NORMAL, CALM, ATTENTION
    }

    private static final int ARC = 16;
    private static final int PAD = 14;
    private static final int BADGE = 36;

    private String value = "0";
    private final String caption;
    private final Icon icon;
    private Color accent;
    private Tone tone = Tone.NORMAL;
    private String hint = "";
    private String compactCaption;
    private Runnable action;
    private boolean hover;
    private boolean pressed;

    public StatCard(String caption, Color accent, Icon icon) {
        this.caption = caption;
        this.accent = accent;
        this.icon = icon;
        setOpaque(false);
        MouseAdapter mouse = new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hover = action != null;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hover = false;
                repaint();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                if (action != null && e.getButton() == MouseEvent.BUTTON1) {
                    pressed = true;
                    repaint();
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                boolean fire = pressed && contains(e.getPoint());
                pressed = false;
                repaint();
                if (fire) {
                    activate();
                }
            }
        };
        addMouseListener(mouse);
        addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                repaint();
            }
        });
        addHierarchyListener(e -> {
            if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0 && !isShowing()) {
                hover = false;
                pressed = false;
            }
        });
        getInputMap(WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "activate");
        getInputMap(WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0), "activate");
        getActionMap().put("activate", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                activate();
            }
        });
    }

    public void setAction(String tooltip, Runnable action) {
        this.action = action;
        setFocusable(action != null);
        setToolTipText(action == null ? null : tooltip);
        setCursor(Cursor.getPredefinedCursor(action == null ? Cursor.DEFAULT_CURSOR : Cursor.HAND_CURSOR));
        getAccessibleContext().setAccessibleName(caption);
        repaint();
    }

    private void activate() {
        if (action != null) {
            action.run();
        }
    }

    public void setValue(String value) {
        this.value = value;
        repaint();
    }

    public void setCompactCaption(String compactCaption) {
        this.compactCaption = compactCaption;
        repaint();
    }

    public void setHint(String hint) {
        this.hint = hint == null ? "" : hint;
        revalidate();
        repaint();
    }

    public void setTone(Tone tone) {
        this.tone = tone;
        repaint();
    }

    public void setAccent(Color accent) {
        this.accent = accent;
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension size = super.getPreferredSize();
        return new Dimension(Math.max(size.width, 120), hint.isEmpty() ? 92 : 112);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        boolean dark = Theme.isDark();
        boolean live = action != null;
        int w = getWidth() - 1;
        int h = getHeight() - 1;
        final int PAD = w < 150 ? 11 : StatCard.PAD;

        Color fill = Theme.surface();
        Color border = Theme.line();
        if (tone == Tone.ATTENTION) {
            fill = mix(fill, accent, dark ? 0.14 : 0.07);
            border = mix(border, accent, 0.7);
        }
        if (live && hover) {
            fill = mix(fill, accent, pressed ? 0.18 : 0.09);
            border = accent;
        }
        RoundRectangle2D shape = new RoundRectangle2D.Double(0, 0, w, h, ARC, ARC);
        g2.setColor(fill);
        g2.fill(shape);
        g2.setColor(border);
        g2.draw(shape);

        if (live && isFocusOwner()) {
            g2.setColor(textAccent());
            g2.setStroke(new BasicStroke(2f));
            g2.draw(new RoundRectangle2D.Double(2, 2, w - 4, h - 4, ARC - 3, ARC - 3));
        }

        if (pressed) {
            g2.translate(0, 1);
        }

        Color badgeFill;
        Color iconColor;
        if (tone == Tone.CALM) {
            badgeFill = mix(Theme.surface(), Theme.muted(), dark ? 0.22 : 0.12);
            iconColor = Theme.muted();
        } else {
            badgeFill = mix(Theme.surface(), accent, dark ? 0.26 : 0.20);
            iconColor = textAccent();
        }
        g2.setColor(badgeFill);
        g2.fill(new RoundRectangle2D.Double(PAD, PAD, BADGE, BADGE, 12, 12));
        drawIcon(g2, icon, PAD + BADGE / 2.0, PAD + BADGE / 2.0, 20, iconColor);

        Font base = baseFont();
        int room = w - 2 * PAD - BADGE - 8;
        float size = 30f;
        Font valueFont = base.deriveFont(Font.BOLD, size);
        FontMetrics fm = g2.getFontMetrics(valueFont);
        while (size > 18f && fm.stringWidth(value) > room) {
            size -= 1f;
            valueFont = base.deriveFont(Font.BOLD, size);
            fm = g2.getFontMetrics(valueFont);
        }
        g2.setFont(valueFont);
        g2.setColor(Theme.heading());
        int valueBase = PAD + (BADGE - (fm.getAscent() + fm.getDescent())) / 2 + fm.getAscent();
        g2.drawString(value, w - PAD - fm.stringWidth(value), valueBase);

        boolean narrow = w < 150;
        Font captionFont = base.deriveFont(Font.BOLD, narrow ? 12f : 13f);
        FontMetrics cm = g2.getFontMetrics(captionFont);
        String label = caption;
        if (compactCaption != null && cm.stringWidth(caption) > w - 2 * PAD) {
            label = compactCaption;
        }
        int captionBase = PAD + BADGE + 10 + cm.getAscent();
        g2.setFont(captionFont);
        g2.setColor(Theme.heading());
        g2.drawString(fit(label, cm, w - 2 * PAD), PAD, captionBase);

        if (!hint.isEmpty()) {
            int hintRoom = w - 2 * PAD - (live ? 16 : 0);
            int hintStyle = tone == Tone.ATTENTION ? Font.BOLD : Font.PLAIN;
            float hintSize = narrow ? 11.5f : 12f;
            Font hintFont = base.deriveFont(hintStyle, hintSize);
            FontMetrics hm = g2.getFontMetrics(hintFont);
            int hintBase = captionBase + cm.getDescent() + 2 + hm.getAscent();
            g2.setFont(hintFont);
            g2.setColor(tone == Tone.ATTENTION ? textAccent() : Theme.muted());
            g2.drawString(fit(hint, hm, hintRoom), PAD, hintBase);
            if (live) {
                int nudge = hover ? 2 : 0;
                int cx = w - PAD - 5 + nudge;
                int cy = hintBase - hm.getAscent() / 2 + 1;
                g2.setColor(hover ? textAccent() : Theme.muted());
                g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(cx - 2, cy - 4, cx + 2, cy);
                g2.drawLine(cx + 2, cy, cx - 2, cy + 4);
            }
        }
        g2.dispose();
    }

    private static Font baseFont() {
        Font font = UIManager.getFont("Label.font");
        return font != null ? font : new Font("Segoe UI", Font.PLAIN, 13);
    }

    private Color textAccent() {
        if (Theme.isDark()) {
            return mix(accent, Color.WHITE, 0.25);
        }
        return mix(accent, Color.BLACK, 0.28);
    }

    private static Color mix(Color a, Color b, double t) {
        int r = (int) Math.round(a.getRed() + (b.getRed() - a.getRed()) * t);
        int g = (int) Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * t);
        int bl = (int) Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * t);
        return new Color(r, g, bl);
    }

    private static String fit(String text, FontMetrics fm, int max) {
        if (fm.stringWidth(text) <= max) {
            return text;
        }
        String dots = "...";
        int end = text.length();
        while (end > 1 && fm.stringWidth(text.substring(0, end) + dots) > max) {
            end--;
        }
        return text.substring(0, end).trim() + dots;
    }

    private static void drawIcon(Graphics2D g, Icon icon, double cx, double cy, double size, Color color) {
        Graphics2D g2 = (Graphics2D) g.create();
        double scale = size / 24.0;
        g2.translate(cx - size / 2, cy - size / 2);
        g2.scale(scale, scale);
        g2.setColor(color);
        g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        switch (icon) {
            case BOOKS: {
                Path2D left = new Path2D.Double();
                left.moveTo(12, 6.5);
                left.curveTo(10, 4.8, 6.5, 4.4, 3.5, 5.4);
                left.lineTo(3.5, 18.4);
                left.curveTo(6.5, 17.4, 10, 17.8, 12, 19.5);
                Path2D right = new Path2D.Double();
                right.moveTo(12, 6.5);
                right.curveTo(14, 4.8, 17.5, 4.4, 20.5, 5.4);
                right.lineTo(20.5, 18.4);
                right.curveTo(17.5, 17.4, 14, 17.8, 12, 19.5);
                g2.draw(left);
                g2.draw(right);
                g2.drawLine(12, 6, 12, 19);
                break;
            }
            case BOOKMARK: {
                g2.draw(new RoundRectangle2D.Double(5, 3, 14, 18, 3, 3));
                Path2D ribbon = new Path2D.Double();
                ribbon.moveTo(10.5, 3);
                ribbon.lineTo(10.5, 11);
                ribbon.lineTo(13.5, 8.8);
                ribbon.lineTo(16.5, 11);
                ribbon.lineTo(16.5, 3);
                g2.draw(ribbon);
                break;
            }
            case CLOCK: {
                g2.draw(new Ellipse2D.Double(3, 3, 18, 18));
                Path2D hands = new Path2D.Double();
                hands.moveTo(12, 7);
                hands.lineTo(12, 12);
                hands.lineTo(15.5, 14);
                g2.draw(hands);
                break;
            }
            case WARNING: {
                Path2D tri = new Path2D.Double();
                tri.moveTo(12, 3.5);
                tri.lineTo(21.5, 20);
                tri.lineTo(2.5, 20);
                tri.closePath();
                g2.draw(tri);
                g2.drawLine(12, 10, 12, 14);
                g2.fill(new Ellipse2D.Double(10.9, 15.9, 2.2, 2.2));
                break;
            }
            case HOURGLASS: {
                g2.drawLine(6, 3, 18, 3);
                g2.drawLine(6, 21, 18, 21);
                Path2D top = new Path2D.Double();
                top.moveTo(7.5, 3);
                top.lineTo(7.5, 6.5);
                top.curveTo(7.5, 9, 10.5, 10.5, 12, 12);
                top.curveTo(13.5, 10.5, 16.5, 9, 16.5, 6.5);
                top.lineTo(16.5, 3);
                Path2D bottom = new Path2D.Double();
                bottom.moveTo(7.5, 21);
                bottom.lineTo(7.5, 17.5);
                bottom.curveTo(7.5, 15, 10.5, 13.5, 12, 12);
                bottom.curveTo(13.5, 13.5, 16.5, 15, 16.5, 17.5);
                bottom.lineTo(16.5, 21);
                g2.draw(top);
                g2.draw(bottom);
                break;
            }
            case PERSON: {
                g2.draw(new Ellipse2D.Double(8.4, 4.4, 7.2, 7.2));
                Path2D body = new Path2D.Double();
                body.moveTo(4.5, 20.5);
                body.curveTo(4.5, 16, 8, 14, 12, 14);
                body.curveTo(16, 14, 19.5, 16, 19.5, 20.5);
                g2.draw(body);
                break;
            }
            default:
                break;
        }
        g2.dispose();
    }
}
