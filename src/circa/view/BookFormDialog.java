package circa.view;

import circa.model.Book;
<<<<<<< HEAD
import circa.service.DateParser;
=======
>>>>>>> a821a9f (90% changes)
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
<<<<<<< HEAD
=======
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
>>>>>>> a821a9f (90% changes)
import javax.swing.JTextField;

public class BookFormDialog extends JDialog {
    private final JTextField idField = new JTextField(18);
    private final JTextField titleField = new JTextField(18);
    private final JTextField authorField = new JTextField(18);
    private final JTextField isbnField = new JTextField(18);
    private final JTextField categoryField = new JTextField(18);
<<<<<<< HEAD
    private final JTextField releaseDateField = new JTextField(18);
    private final JTextField copiesField = new JTextField(18);
=======
    private final DatePicker releaseDatePicker = new DatePicker(() -> { });
    private final JTextField publisherField = new JTextField(18);
    private final JTextField languageField = new JTextField(18);
    private final JTextField pagesField = new JTextField(18);
    private final JTextArea synopsisArea = new JTextArea(5, 36);
    private final JTextField copiesField = new JTextField(18);
    private final JPanel preview = new JPanel(new BorderLayout(5, 5));
    private java.io.File chosenCover;
>>>>>>> a821a9f (90% changes)
    private boolean confirmed;

    public BookFormDialog(Window owner, Book existing) {
        super(owner, existing == null ? "Add Book" : "Edit Book", ModalityType.APPLICATION_MODAL);
        if (existing != null) {
            idField.setText(existing.getId());
            idField.setEditable(false);
            titleField.setText(existing.getTitle());
            authorField.setText(existing.getAuthor());
            isbnField.setText(existing.getIsbn());
            categoryField.setText(existing.getCategory());
<<<<<<< HEAD
            releaseDateField.setText(Formats.date(existing.getReleaseDate()));
=======
            releaseDatePicker.setDate(existing.getReleaseDate());
            publisherField.setText(existing.getPublisher());
            languageField.setText(existing.getLanguage());
            pagesField.setText(existing.getPages());
            synopsisArea.setText(existing.getSynopsis());
>>>>>>> a821a9f (90% changes)
            copiesField.setText(String.valueOf(existing.getTotalCopies()));
        } else {
            copiesField.setText("1");
        }

        JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));
        form.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        form.add(new JLabel("Book ID:"));
        form.add(idField);
        form.add(new JLabel("Title:"));
        form.add(titleField);
        form.add(new JLabel("Author:"));
        form.add(authorField);
        form.add(new JLabel("ISBN:"));
        form.add(isbnField);
        form.add(new JLabel("Category:"));
        form.add(categoryField);
<<<<<<< HEAD
        form.add(new JLabel("Release Date (" + DateParser.FORMAT_HINT + "):"));
        form.add(releaseDateField);
=======
        releaseDatePicker.setLimits(null, java.time.LocalDate.now());
        form.add(new JLabel("Release Date:"));
        form.add(releaseDatePicker);
        form.add(new JLabel("Publisher:"));
        form.add(publisherField);
        form.add(new JLabel("Language:"));
        form.add(languageField);
        form.add(new JLabel("Pages:"));
        form.add(pagesField);
>>>>>>> a821a9f (90% changes)
        form.add(new JLabel("Copies:"));
        form.add(copiesField);

        JButton save = new JButton("Save");
        JButton cancel = new JButton("Cancel");
        save.addActionListener(e -> {
            confirmed = true;
            dispose();
        });
        cancel.addActionListener(e -> dispose());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(save);
        buttons.add(cancel);

<<<<<<< HEAD
        add(form, BorderLayout.CENTER);
=======
        synopsisArea.setLineWrap(true);
        synopsisArea.setWrapStyleWord(true);
        JScrollPane synopsis = new JScrollPane(synopsisArea);
        synopsis.setBorder(BorderFactory.createTitledBorder("Synopsis"));

        JButton choose = new JButton("Choose Picture...");
        choose.addActionListener(e -> choosePicture());
        preview.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 10));
        preview.add(Widgets.cover(existing == null ? "" : existing.getCoverPath(), 150, 190), BorderLayout.CENTER);
        preview.add(choose, BorderLayout.SOUTH);

        add(preview, BorderLayout.EAST);
        add(form, BorderLayout.NORTH);
        add(synopsis, BorderLayout.CENTER);
>>>>>>> a821a9f (90% changes)
        add(buttons, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(owner);
    }

<<<<<<< HEAD
=======
    private void choosePicture() {
        javax.swing.JFileChooser chooser = new javax.swing.JFileChooser();
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                "Pictures (PNG, JPG, GIF)", "png", "jpg", "jpeg", "gif"));
        if (chooser.showOpenDialog(this) != javax.swing.JFileChooser.APPROVE_OPTION) {
            return;
        }
        chosenCover = chooser.getSelectedFile();
        preview.remove(((BorderLayout) preview.getLayout()).getLayoutComponent(BorderLayout.CENTER));
        preview.add(Widgets.cover(chosenCover.getPath(), 150, 190), BorderLayout.CENTER);
        preview.revalidate();
        preview.repaint();
    }

    /** The newly chosen picture file, or null if none was chosen. */
    public java.io.File getChosenCover() {
        return chosenCover;
    }

>>>>>>> a821a9f (90% changes)
    public boolean isConfirmed() {
        return confirmed;
    }

    public String getBookId() {
        return idField.getText();
    }

    public String getBookTitle() {
        return titleField.getText();
    }

    public String getAuthor() {
        return authorField.getText();
    }

    public String getIsbn() {
        return isbnField.getText();
    }

    public String getCategory() {
        return categoryField.getText();
    }

    public String getReleaseDateText() {
<<<<<<< HEAD
        return releaseDateField.getText();
=======
        return releaseDatePicker.getDate() == null ? "" : Formats.date(releaseDatePicker.getDate());
    }

    public String getSynopsis() {
        return synopsisArea.getText();
    }

    public String getPublisher() {
        return publisherField.getText();
    }

    public String getLanguage() {
        return languageField.getText();
    }

    public String getPages() {
        return pagesField.getText();
>>>>>>> a821a9f (90% changes)
    }

    public String getCopiesText() {
        return copiesField.getText();
    }
}
