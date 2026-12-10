package circa.view;

import circa.controller.AdminController;
import circa.controller.Result;
import circa.model.Student;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
<<<<<<< HEAD
import javax.swing.SwingUtilities;
=======
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
>>>>>>> a821a9f (90% changes)
import javax.swing.table.DefaultTableModel;

public class ManageStudentsPanel extends RefreshablePanel {
    private final AdminController controller;
<<<<<<< HEAD
=======
    private final JTextField searchField = new JTextField();
>>>>>>> a821a9f (90% changes)
    private final DefaultTableModel model = Widgets.readOnlyModel("Student ID", "Name", "Active Loans");
    private final JTable table = new JTable(model);
    private Student[] rows = new Student[0];

    public ManageStudentsPanel(AdminController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton addButton = new JButton("+ Add Student");
        JButton resetButton = new JButton("Reset Password");
        JButton removeButton = new JButton("Remove Student");
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.add(addButton);
        actions.add(resetButton);
        actions.add(removeButton);

<<<<<<< HEAD
        add(new JLabel("Manage Students / Users"), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(actions, BorderLayout.SOUTH);

=======
        JPanel toolbar = new JPanel(new BorderLayout(10, 0));
        toolbar.add(searchField, BorderLayout.CENTER);
        JPanel north = new JPanel(new BorderLayout(5, 10));
        north.add(new JLabel("Manage Students / Users (search by student ID or name)"), BorderLayout.NORTH);
        north.add(toolbar, BorderLayout.CENTER);

        add(north, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(actions, BorderLayout.SOUTH);

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                refresh();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                refresh();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                refresh();
            }
        });
>>>>>>> a821a9f (90% changes)
        addButton.addActionListener(e -> addStudent());
        resetButton.addActionListener(e -> resetPassword());
        removeButton.addActionListener(e -> removeStudent());
    }

    private Student selectedStudent() {
        int row = table.getSelectedRow();
        if (row < 0) {
            Messages.info(this, "Select a student first.");
            return null;
        }
        return rows[row];
    }

    private void addStudent() {
        RegisterDialog dialog = new RegisterDialog(SwingUtilities.getWindowAncestor(this), "Add Student");
        dialog.setVisible(true);
        if (dialog.isConfirmed()) {
            Messages.show(this, controller.addStudent(dialog.getStudentId(), dialog.getFullName(), dialog.getPassword()));
            refresh();
        }
    }

    private void resetPassword() {
        Student student = selectedStudent();
        if (student == null) {
            return;
        }
        String password = JOptionPane.showInputDialog(this, "New password for " + student.getId() + ":");
        if (password == null) {
            return;
        }
        Result<Void> result = controller.resetPassword(student.getId(), password);
        Messages.show(this, result);
    }

    private void removeStudent() {
        Student student = selectedStudent();
        if (student == null || !Messages.confirm(this, "Remove " + student.getName() + "?")) {
            return;
        }
        Messages.show(this, controller.removeStudent(student.getId()));
        refresh();
    }

<<<<<<< HEAD
    @Override
    public void refresh() {
        rows = controller.students();
=======
    private boolean matches(Student student, String key) {
        return student.getId().toLowerCase().contains(key)
                || student.getName().toLowerCase().contains(key);
    }

    @Override
    public void refresh() {
        String key = searchField.getText().trim().toLowerCase();
        Student[] all = controller.students();
        int count = 0;
        Student[] filtered = new Student[all.length];
        for (Student student : all) {
            if (matches(student, key)) {
                filtered[count++] = student;
            }
        }
        rows = java.util.Arrays.copyOf(filtered, count);
>>>>>>> a821a9f (90% changes)
        model.setRowCount(0);
        for (Student student : rows) {
            model.addRow(new Object[]{student.getId(), student.getName(), controller.activeLoanCount(student)});
        }
    }
}
