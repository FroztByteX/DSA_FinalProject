package circa.view;

import circa.controller.AuthController;
import circa.controller.Result;
import circa.model.Person;
import circa.model.Student;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.font.TextAttribute;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JSeparator;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

public class LoginFrame extends JFrame {
    private final AuthController controller;
    private final Consumer<Person> onSuccess;
    private final JTextField idField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();

    public LoginFrame(AuthController controller, Consumer<Person> onSuccess) {
        super("CIRCA - Login");
        this.controller = controller;
        this.onSuccess = onSuccess;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);
        addWindowStateListener(e -> {
            if ((e.getNewState() & MAXIMIZED_BOTH) != 0) {
                setExtendedState(e.getNewState() & ~MAXIMIZED_BOTH);
            }
        });

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setOpaque(false);
        root.setBorder(BorderFactory.createEmptyBorder(15, 30, 15, 30));

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        JLabel logo = Widgets.logo(120, 120);
        logo.setAlignmentX(CENTER_ALIGNMENT);
        JLabel title = new JLabel("CIRCA: LIBRARY RESERVATION", SwingConstants.CENTER);
        title.setAlignmentX(CENTER_ALIGNMENT);
        title.setFont(title.getFont().deriveFont(Font.BOLD));
        JLabel subtitle = new JLabel("AND BORROWING SYSTEM", SwingConstants.CENTER);
        subtitle.setAlignmentX(CENTER_ALIGNMENT);
        subtitle.setFont(subtitle.getFont().deriveFont(Font.BOLD));
        top.add(logo);
        top.add(Box.createVerticalStrut(10));
        top.add(title);
        top.add(subtitle);

        JButton loginButton = new JButton("LOGIN");
        JButton forgotButton = new JButton("Forgot Password?");
        JButton registerButton = new JButton("Register / Create Account");
        styleLoginButton(loginButton);
        styleLinkButton(forgotButton);
        styleButton(registerButton);

        JPanel form = new JPanel(new GridLayout(0, 1, 5, 5));
        form.setOpaque(false);
        form.add(new JLabel("Username / Student ID"));
        form.add(idField);
        form.add(new JLabel("Password"));
        form.add(new PasswordToggleField(passwordField));
        form.add(loginButton);
        form.add(forgotButton);
        form.add(new JSeparator());
        form.add(new JLabel("New here?", SwingConstants.CENTER));
        form.add(registerButton);

        root.add(top, BorderLayout.NORTH);
        root.add(form, BorderLayout.CENTER);
        root.setPreferredSize(new Dimension(360, root.getPreferredSize().height));
        Card card = new Card();
        card.add(root, BorderLayout.CENTER);
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setOpaque(false);
        wrapper.add(card);

        JButton themeButton = new GlassButton();
        ThemeIcon.apply(themeButton);
        themeButton.addActionListener(e -> {
            Theme.setDark(!Theme.isDark());
            Theme.apply(this);
            ThemeIcon.apply(themeButton);
        });
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
        topBar.setOpaque(false);
        topBar.add(themeButton);

        JPanel outer = new Backdrop(new BorderLayout());
        outer.add(topBar, BorderLayout.NORTH);
        outer.add(wrapper, BorderLayout.CENTER);
        add(outer);

        loginButton.addActionListener(e -> attemptLogin());
        passwordField.addActionListener(e -> attemptLogin());
        forgotButton.addActionListener(e -> new ForgotPasswordDialog(this, controller).setVisible(true));
        registerButton.addActionListener(e -> attemptRegister());

        setSize(480, 720);
        setLocationRelativeTo(null);
    }

    private static void styleLoginButton(JButton button) {
        button.setBackground(Theme.GOLD);
        button.setForeground(Theme.NAVY);
        button.setFont(button.getFont().deriveFont(Font.BOLD));
        button.setFocusPainted(false);
        button.getModel().addChangeListener(e ->
                button.setForeground(button.getModel().isPressed() ? Color.WHITE : Theme.NAVY));
    }

    private static void styleLinkButton(JButton button) {
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setOpaque(false);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        Map<TextAttribute, Object> underline = new HashMap<>();
        underline.put(TextAttribute.UNDERLINE, TextAttribute.UNDERLINE_ON);
        button.setFont(button.getFont().deriveFont(underline));
        Theme.tint(button, null, Theme.Role.HEADING);
    }

    private static void styleButton(JButton button) {
        button.setBackground(Theme.NAVY);
        button.setFont(button.getFont().deriveFont(Font.BOLD));
        button.setFocusPainted(false);
    }

    private void attemptLogin() {
        Result<Person> result = controller.login(idField.getText(), new String(passwordField.getPassword()));
        if (!result.isSuccess()) {
            Messages.show(this, result);
            return;
        }
        dispose();
        onSuccess.accept(result.getValue());
    }

    private void attemptRegister() {
        RegisterDialog dialog = new RegisterDialog(this, "Create Account");
        dialog.setVisible(true);
        if (!dialog.isConfirmed()) {
            return;
        }
        Result<Student> result = controller.register(dialog.getStudentId(), dialog.getFullName(), dialog.getPassword());
        Messages.show(this, result);
        if (result.isSuccess()) {
            idField.setText(result.getValue().getId());
            passwordField.setText("");
        }
    }

    private static final class GlassButton extends JButton {
        private GlassButton() {
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setRolloverEnabled(true);
            setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
            setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            boolean dark = Theme.isDark();
            boolean hover = getModel().isRollover();
            boolean pressed = getModel().isPressed();
            int w = getWidth() - 2;
            int h = getHeight() - 2;
            RoundRectangle2D glass = new RoundRectangle2D.Double(1, 1, w, h, 16, 16);
            Backdrop backdrop = (Backdrop) SwingUtilities.getAncestorOfClass(Backdrop.class, this);
            if (backdrop != null) {
                BufferedImage frosted = backdrop.frosted();
                if (frosted != null) {
                    java.awt.Point origin = SwingUtilities.convertPoint(this, 0, 0, backdrop);
                    Graphics2D clip = (Graphics2D) g2.create();
                    clip.clip(glass);
                    clip.drawImage(frosted, -origin.x, -origin.y, null);
                    clip.dispose();
                }
            }
            int tintAlpha = pressed ? 130 : hover ? 105 : 80;
            g2.setColor(dark ? new Color(255, 255, 255, pressed ? 70 : hover ? 56 : 38) : new Color(30, 52, 118, tintAlpha));
            g2.fill(glass);
            g2.setPaint(new GradientPaint(0, 1, new Color(255, 255, 255, dark ? 60 : 110),
                    0, 1 + h * 0.6f, new Color(255, 255, 255, 0)));
            g2.fill(glass);
            g2.setStroke(new java.awt.BasicStroke(1.3f));
            g2.setPaint(new GradientPaint(1, 1, new Color(255, 255, 255, dark ? 170 : 230),
                    1 + w, 1 + h, new Color(255, 255, 255, dark ? 50 : 90)));
            g2.draw(new RoundRectangle2D.Double(1.6, 1.6, w - 1.2, h - 1.2, 16, 16));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static final class Card extends JPanel {
        private Card() {
            super(new BorderLayout());
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(8, 6, 14, 6));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            boolean dark = Theme.isDark();
            int w = getWidth() - 16;
            int h = getHeight() - 16;
            for (int i = 10; i > 0; i--) {
                g2.setColor(new Color(0, 0, 0, dark ? 16 : 8));
                g2.fill(new RoundRectangle2D.Double(8 - i, 8 - i + 8, w + i * 2, h + i * 2, 30 + i, 30 + i));
            }
            RoundRectangle2D glass = new RoundRectangle2D.Double(8, 8, w, h, 28, 28);
            Backdrop backdrop = (Backdrop) SwingUtilities.getAncestorOfClass(Backdrop.class, this);
            if (backdrop != null) {
                BufferedImage frosted = backdrop.frosted();
                if (frosted != null) {
                    java.awt.Point origin = SwingUtilities.convertPoint(this, 0, 0, backdrop);
                    Graphics2D clip = (Graphics2D) g2.create();
                    clip.clip(glass);
                    clip.drawImage(frosted, -origin.x, -origin.y, null);
                    clip.dispose();
                }
            }
            g2.setColor(dark ? new Color(12, 18, 34, 120) : new Color(255, 255, 255, 120));
            g2.fill(glass);
            g2.setPaint(new GradientPaint(0, 8, new Color(255, 255, 255, dark ? 38 : 110),
                    0, 8 + h * 0.5f, new Color(255, 255, 255, 0)));
            g2.fill(glass);
            g2.setStroke(new java.awt.BasicStroke(1.4f));
            g2.setPaint(new GradientPaint(8, 8, new Color(255, 255, 255, dark ? 140 : 230),
                    8 + w, 8 + h, new Color(255, 255, 255, dark ? 30 : 70)));
            g2.draw(new RoundRectangle2D.Double(8.7, 8.7, w - 1.4, h - 1.4, 28, 28));
            g2.dispose();
        }
    }

    private static final class Backdrop extends JPanel {
        private BufferedImage scene;
        private BufferedImage blurred;
        private boolean sceneDark;

        private Backdrop(BorderLayout layout) {
            super(layout);
        }

        private void ensureScene() {
            int w = getWidth();
            int h = getHeight();
            boolean dark = Theme.isDark();
            if (w <= 0 || h <= 0) {
                return;
            }
            if (scene != null && scene.getWidth() == w && scene.getHeight() == h && sceneDark == dark) {
                return;
            }
            scene = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
            Graphics2D g2 = scene.createGraphics();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            paintScene(g2, w, h, dark);
            g2.dispose();
            blurred = blur(scene, 14, 3);
            sceneDark = dark;
        }

        private BufferedImage frosted() {
            ensureScene();
            return blurred;
        }

        @Override
        protected void paintComponent(Graphics g) {
            ensureScene();
            if (scene != null) {
                g.drawImage(scene, 0, 0, null);
            }
        }

        private static void paintScene(Graphics2D g2, int w, int h, boolean dark) {
            g2.setPaint(new GradientPaint(0, 0, dark ? new Color(0x0A0F1A) : new Color(0xBBD3F7),
                    w, h, dark ? new Color(0x1E2745) : new Color(0xFFEFC4)));
            g2.fillRect(0, 0, w, h);

            Color[] palette = dark
                    ? new Color[]{new Color(0x3B4F85), new Color(0x5568A3), new Color(0xB89A32), new Color(0x2C3A6B), new Color(0x4F7FE0), new Color(0x7B6FC9)}
                    : new Color[]{new Color(0x1F2A44), new Color(0x4F7FE0), new Color(0xE9B93A), new Color(0x33426B), new Color(0x8FB1F4), new Color(0x8B7FD9)};
            Random random = new Random(21);
            int rowHeight = 150;
            int boardHeight = 10;
            for (int base = rowHeight; base < h + rowHeight; base += rowHeight) {
                int x = -10;
                while (x < w) {
                    int bookW = 20 + random.nextInt(22);
                    int bookH = 78 + random.nextInt(58);
                    Color c = palette[random.nextInt(palette.length)];
                    g2.setColor(c);
                    g2.fillRoundRect(x, base - bookH, bookW, bookH, 5, 5);
                    g2.setColor(new Color(255, 255, 255, dark ? 46 : 80));
                    g2.fillRect(x + 4, base - bookH + 12, bookW - 8, 3);
                    g2.fillRect(x + 4, base - 20, bookW - 8, 3);
                    g2.setColor(new Color(0, 0, 0, 55));
                    g2.drawRoundRect(x, base - bookH, bookW, bookH, 5, 5);
                    x += bookW + 2;
                }
                g2.setPaint(new GradientPaint(0, base, dark ? new Color(0x4A3A22) : new Color(0xB48A45),
                        0, base + boardHeight, dark ? new Color(0x2A2013) : new Color(0x7A5B2B)));
                g2.fillRect(0, base, w, boardHeight);
                g2.setColor(Theme.GOLD);
                g2.fillRect(0, base, w, 2);
            }

            g2.setPaint(new GradientPaint(0, 0, new Color(dark ? 0x0A0F1A : 0xDCE8FB), 0, h,
                    new Color(dark ? 0x1B2340 : 0xFFF4D6)));
            java.awt.Composite old = g2.getComposite();
            g2.setComposite(java.awt.AlphaComposite.getInstance(java.awt.AlphaComposite.SRC_OVER, dark ? 0.35f : 0.3f));
            g2.fillRect(0, 0, w, h);
            g2.setComposite(old);

            g2.setPaint(new RadialGradientPaint(w * 0.85f, h * 0.12f, 260f, new float[]{0f, 1f},
                    new Color[]{new Color(255, 217, 90, dark ? 120 : 170), new Color(255, 217, 90, 0)}));
            g2.fillRect(0, 0, w, h);
            g2.setPaint(new RadialGradientPaint(w * 0.1f, h * 0.9f, 300f, new float[]{0f, 1f},
                    new Color[]{new Color(91, 141, 239, dark ? 130 : 120), new Color(91, 141, 239, 0)}));
            g2.fillRect(0, 0, w, h);
        }

        private static BufferedImage blur(BufferedImage source, int radius, int passes) {
            int w = source.getWidth();
            int h = source.getHeight();
            int[] pixels = source.getRGB(0, 0, w, h, null, 0, w);
            int[] buffer = new int[pixels.length];
            for (int i = 0; i < passes; i++) {
                boxBlur(pixels, buffer, w, h, radius, true);
                boxBlur(buffer, pixels, w, h, radius, false);
            }
            BufferedImage result = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
            result.setRGB(0, 0, w, h, pixels, 0, w);
            return result;
        }

        private static void boxBlur(int[] in, int[] out, int w, int h, int radius, boolean horizontal) {
            int lines = horizontal ? h : w;
            int length = horizontal ? w : h;
            int window = radius * 2 + 1;
            for (int line = 0; line < lines; line++) {
                int r = 0;
                int gr = 0;
                int b = 0;
                for (int k = -radius; k <= radius; k++) {
                    int idx = horizontal ? line * w + clamp(k, length) : clamp(k, length) * w + line;
                    r += (in[idx] >> 16) & 255;
                    gr += (in[idx] >> 8) & 255;
                    b += in[idx] & 255;
                }
                for (int pos = 0; pos < length; pos++) {
                    int idx = horizontal ? line * w + pos : pos * w + line;
                    out[idx] = ((r / window) << 16) | ((gr / window) << 8) | (b / window);
                    int add = horizontal ? line * w + clamp(pos + radius + 1, length) : clamp(pos + radius + 1, length) * w + line;
                    int drop = horizontal ? line * w + clamp(pos - radius, length) : clamp(pos - radius, length) * w + line;
                    r += ((in[add] >> 16) & 255) - ((in[drop] >> 16) & 255);
                    gr += ((in[add] >> 8) & 255) - ((in[drop] >> 8) & 255);
                    b += (in[add] & 255) - (in[drop] & 255);
                }
            }
        }

        private static int clamp(int value, int length) {
            return Math.max(0, Math.min(length - 1, value));
        }
    }
}
