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
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.font.TextAttribute;
import java.util.HashMap;
import java.util.Map;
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

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(15, 30, 15, 30));

        JPanel top = new JPanel();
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
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.add(root);

        JButton themeButton = new JButton();
        ThemeIcon.apply(themeButton);
        themeButton.addActionListener(e -> {
            Theme.setDark(!Theme.isDark());
            Theme.apply(this);
            ThemeIcon.apply(themeButton);
        });
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
        topBar.add(themeButton);

        JPanel outer = new JPanel(new BorderLayout());
        outer.add(topBar, BorderLayout.NORTH);
        outer.add(wrapper, BorderLayout.CENTER);
        add(outer);

        loginButton.addActionListener(e -> attemptLogin());
        passwordField.addActionListener(e -> attemptLogin());
        forgotButton.addActionListener(e -> Messages.info(this,
                "Please ask a librarian to reset your password."));
        registerButton.addActionListener(e -> attemptRegister());

        setMinimumSize(new Dimension(440, 640));
        setSize(440, 640);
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
        button.setBackground(Color.WHITE);
        button.setForeground(Theme.NAVY);
        button.setBorder(BorderFactory.createLineBorder(Theme.NAVY));
        button.setBorderPainted(true);
        button.setFont(button.getFont().deriveFont(Font.BOLD));
        button.setFocusPainted(false);
        button.getModel().addChangeListener(e -> 
            button.setForeground(button.getModel().isPressed() ? Color.WHITE : Theme.NAVY));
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
}