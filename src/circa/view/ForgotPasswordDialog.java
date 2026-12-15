package circa.view;

import circa.controller.AuthController;
import circa.controller.Result;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

public class ForgotPasswordDialog extends JDialog {
    private final JTextField idField = new JTextField(15);
    private final JPasswordField currentField = new JPasswordField(15);
    private final JPasswordField newField = new JPasswordField(15);

    public ForgotPasswordDialog(Window owner, AuthController controller) {
        super(owner, "Forgot Password", ModalityType.APPLICATION_MODAL);
        JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));
        form.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        form.add(new JLabel("Student ID:"));
        form.add(idField);
        form.add(new JLabel("Current password:"));
        form.add(new PasswordToggleField(currentField));
        form.add(new JLabel("New password:"));
        form.add(new PasswordToggleField(newField));

        JButton ok = new JButton("Change Password");
        JButton cancel = new JButton("Cancel");
        ok.addActionListener(e -> {
            Result<Void> result = controller.changePassword(idField.getText(),
                    new String(currentField.getPassword()), new String(newField.getPassword()));
            Messages.show(this, result);
            if (result.isSuccess()) {
                dispose();
            }
        });
        cancel.addActionListener(e -> dispose());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(ok);
        buttons.add(cancel);

        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(ok);
        pack();
        setLocationRelativeTo(owner);
    }
}
