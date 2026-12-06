package circa.service;

import circa.model.Book;
import java.time.LocalDate;
import java.util.Comparator;

public enum BookSort {
    TITLE("Title", Comparator.comparing((Book b) -> b.getTitle().toLowerCase())),
    AUTHOR("Author", Comparator.comparing((Book b) -> b.getAuthor().toLowerCase())),
    CATEGORY("Category", Comparator.comparing((Book b) -> b.getCategory().toLowerCase())),
    ID("Book ID", Comparator.comparing((Book b) -> b.getId())),
    RELEASE_NEWEST("Release date (newest)", Comparator.comparing((Book b) -> b.getReleaseDate(),
            Comparator.nullsLast(Comparator.<LocalDate>reverseOrder()))),
    RELEASE_OLDEST("Release date (oldest)", Comparator.comparing((Book b) -> b.getReleaseDate(),
            Comparator.nullsLast(Comparator.<LocalDate>naturalOrder())));

    private final String label;
    private final Comparator<Book> comparator;

    BookSort(String label, Comparator<Book> comparator) {
        this.label = label;
        this.comparator = comparator;
    }

    public Comparator<Book> comparator() {
        return comparator;
    }

    @Override
    public String toString() {
        return label;
    }
}
