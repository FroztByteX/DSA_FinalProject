package circa;

import circa.controller.AdminController;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;

/** Adds a few classic books (no pictures; add them with Edit), once. Books you delete are not added again. */
final class SampleBooks {
    private static final Path MARKER = Paths.get("data", "sample_books_added.txt");

    // id, title, author, category, release date, publisher, language, synopsis
    private static final String[][] BOOKS = {
        {"S001", "Noli Me Tangere", "Jose Rizal", "Filipino Classics", "1887-03-29",
            "Berliner Buchdruckerei", "Spanish",
            "Ibarra returns from Europe and faces the abuses of colonial rule in his hometown."},
        {"S002", "El Filibusterismo", "Jose Rizal", "Filipino Classics", "1891-09-18",
            "F. Meyer-Van Loo", "Spanish",
            "Years later, a mysterious jeweler named Simoun plots revenge against a corrupt system."},
        {"S003", "Pride and Prejudice", "Jane Austen", "Romance", "1813-01-28",
            "T. Egerton", "English",
            "Elizabeth Bennet and Mr. Darcy must get past first impressions."},
        {"S004", "Alice's Adventures in Wonderland", "Lewis Carroll", "Fantasy", "1865-11-26",
            "Macmillan", "English",
            "A girl follows a rabbit into a strange world where logic is turned upside down."},
        {"S005", "Frankenstein", "Mary Shelley", "Horror", "1818-01-01",
            "Lackington", "English",
            "A young scientist creates a living being and then abandons it, with tragic results."},
        {"S006", "Dracula", "Bram Stoker", "Horror", "1897-05-26",
            "Archibald Constable", "English",
            "A small group works to stop a vampire count who has travelled to England."},
    };

    private SampleBooks() {
    }

    /** Removes the coloured covers an earlier version generated (300 x 420). Your own pictures stay. */
    private static void removeOldCovers(AdminController controller) {
        String[] colours = {"7A1F2B", "2B2B2B", "2F5D50", "1F5C8B", "3D4A2A", "4B1D52"};
        for (int i = 0; i < BOOKS.length; i++) {
            circa.model.Book book = controller.findBook(BOOKS[i][0]);
            if (book == null || book.getCoverPath().isEmpty()) {
                continue;
            }
            try {
                java.awt.image.BufferedImage image =
                        javax.imageio.ImageIO.read(new java.io.File(book.getCoverPath()));
                if (image != null && image.getWidth() == 300 && image.getHeight() == 420
                        && (image.getRGB(0, 0) & 0xFFFFFF) == Integer.parseInt(colours[i], 16)) {
                    book.setCoverPath("");
                }
            } catch (IOException e) {
                System.err.println("Could not check a cover: " + e.getMessage());
            }
        }
    }

    static void addOnce(AdminController controller) {
        removeOldCovers(controller);
        if (Files.exists(MARKER)) {
            return;
        }
        try {
            for (String[] b : BOOKS) {
                if (controller.findBook(b[0]) != null) {
                    continue;
                }
                controller.addBook(b[0], b[1], b[2], "", b[3], 3, LocalDate.parse(b[4]));
                controller.setMoreDetails(b[0], b[7], b[5], b[6], "");
            }
            Files.writeString(MARKER, "Sample books were added.");
        } catch (IOException e) {
            System.err.println("Could not add the sample books: " + e.getMessage());
        }
    }
}
