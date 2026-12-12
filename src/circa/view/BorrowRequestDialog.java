package circa.view;

import circa.controller.StudentController;
import circa.model.Book;
import circa.model.Student;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.time.LocalDate;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

  
public class BorrowRequestDialog extends JDialog {
    private final JTextArea purposeArea = new JTextArea(4, 30);
    private final JCheckBox agreeBox = new JCheckBox("I will return the book on or before the due date.");
    private String purpose;

    private BorrowRequestDialog(Window owner, Student student, Book book, int loanDays, int maxPurposeLength) {
        super(owner, "Borrow Request Form", ModalityType.APPLICATION_MODAL);
        purposeArea.setLineWrap(true);
        purposeArea.setWrapStyleWord(true);

        LocalDate today = LocalDate.now();
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(12, 14, 6, 14));
        int row = 0;
        row = addRow(form, row, "Student:", student.getName() + " (" + student.getId() + ")");
        row = addRow(form, row, "Book:", book.getTitle() + " by " + book.getAuthor());
        row = addRow(form, row, "Book ID:", book.getId());
        row = addRow(form, row, "Request date:", Formats.date(today));
        row = addRow(form, row, "Loan period:", loanDays + " days (due "
                + Formats.date(today.plusDays(loanDays)) + " if approved today)");

        GridBagConstraints label = constraints(0, row);
        form.add(new JLabel("Purpose / reason:"), label);
        GridBagConstraints field = constraints(1, row++);
        field.weightx = 1;
        field.fill = GridBagConstraints.BOTH;
        form.add(new JScrollPane(purposeArea), field);

        GridBagConstraints agree = constraints(1, row++);
        form.add(agreeBox, agree);
        GridBagConstraints note = constraints(1, row);
        form.add(new JLabel("<html>Your request goes to the librarian. The book is issued only after approval"
                + " (max " + maxPurposeLength + " characters for the purpose).</html>"), note);

        JButton submit = new JButton("Submit Request");
        JButton cancel = new JButton("Cancel");
        submit.addActionListener(e -> submit());
        cancel.addActionListener(e -> dispose());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(cancel);
        buttons.add(submit);

        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(submit);
        pack();
        setLocationRelativeTo(owner);
    }

    private static GridBagConstraints constraints(int column, int row) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = column;
        c.gridy = row;
        c.anchor = GridBagConstraints.NORTHWEST;
        c.insets = new Insets(4, 4, 4, 4);
        return c;
    }

    private static int addRow(JPanel form, int row, String caption, String value) {
        form.add(new JLabel(caption), constraints(0, row));
        form.add(new JLabel(value), constraints(1, row));
        return row + 1;
    }

    private void submit() {
        if (purposeArea.getText().isBlank()) {
            Messages.info(this, "Please write why you need the book.");
            return;
        }
        if (!agreeBox.isSelected()) {
            Messages.info(this, "Please tick the box to confirm you will return the book on time.");
            return;
        }
        purpose = purposeArea.getText().trim();
        dispose();
    }

      
    public static void open(Component parent, Student student, StudentController controller, Book book) {
        String purpose = ask(parent, student, book, controller.loanDays(), controller.maxPurposeLength());
        if (purpose != null) {
            Messages.show(parent, controller.submitBorrowRequest(student, book.getId(), purpose));
        }
    }

      
    private static String ask(Component parent, Student student, Book book, int loanDays, int maxPurposeLength) {
        BorrowRequestDialog dialog = new BorrowRequestDialog(SwingUtilities.getWindowAncestor(parent), student, book,
                loanDays, maxPurposeLength);
        dialog.setVisible(true);
        return dialog.purpose;
    }
}
