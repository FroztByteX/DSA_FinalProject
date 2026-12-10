package circa.model;

import circa.structures.MyQueue;
import java.time.LocalDate;
<<<<<<< HEAD
=======
import java.time.LocalDateTime;
>>>>>>> a821a9f (90% changes)

public class Book {
    private final String id;
    private String title;
    private String author;
    private String isbn;
    private String category;
    private LocalDate releaseDate;
    private int totalCopies;
    private int availableCopies;
<<<<<<< HEAD
=======
    private String synopsis = "";
    private String publisher = "";
    private String language = "";
    private String pages = "";
    private LocalDateTime addedAt;
    private String coverPath = "";
>>>>>>> a821a9f (90% changes)
    private final MyQueue<String> reservations = new MyQueue<>();

    public Book(String id, String title, String author, String isbn, String category, int totalCopies) {
        this(id, title, author, isbn, category, totalCopies, null);
    }

    public Book(String id, String title, String author, String isbn, String category, int totalCopies,
                LocalDate releaseDate) {
        this.releaseDate = releaseDate;
        this.id = id.trim().toUpperCase();
        this.title = title.trim();
        this.author = author.trim();
        this.isbn = isbn.trim();
        this.category = category.trim();
        this.totalCopies = totalCopies;
        this.availableCopies = totalCopies;
    }

<<<<<<< HEAD
=======
    public String getSynopsis() {
        return synopsis;
    }

    public String getPublisher() {
        return publisher;
    }

    public String getLanguage() {
        return language;
    }

    public String getPages() {
        return pages;
    }

    public String getCoverPath() {
        return coverPath;
    }

    public void setCoverPath(String coverPath) {
        this.coverPath = coverPath;
    }

    public LocalDateTime getAddedAt() {
        return addedAt;
    }

    public void setAddedAt(LocalDateTime addedAt) {
        this.addedAt = addedAt;
    }

    public void setMoreDetails(String synopsis, String publisher, String language, String pages) {
        this.synopsis = synopsis.trim();
        this.publisher = publisher.trim();
        this.language = language.trim();
        this.pages = pages.trim();
    }

>>>>>>> a821a9f (90% changes)
    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public String getIsbn() {
        return isbn;
    }

    public String getCategory() {
        return category;
    }

    public LocalDate getReleaseDate() {
        return releaseDate;
    }

    public int getTotalCopies() {
        return totalCopies;
    }

    public int getAvailableCopies() {
        return availableCopies;
    }

    public int getBorrowedCopies() {
        return totalCopies - availableCopies;
    }

    public MyQueue<String> getReservations() {
        return reservations;
    }

    public boolean isAvailable() {
        return availableCopies > 0;
    }

    public String getStatus() {
        return isAvailable() ? "Available" : "Borrowed";
    }

    public void updateDetails(String title, String author, String isbn, String category, LocalDate releaseDate) {
        this.releaseDate = releaseDate;
        this.title = title.trim();
        this.author = author.trim();
        this.isbn = isbn.trim();
        this.category = category.trim();
    }

    public void updateTotalCopies(int newTotal) {
        if (newTotal < getBorrowedCopies()) {
            throw new IllegalArgumentException("Total copies cannot be lower than copies currently borrowed.");
        }
        availableCopies += newTotal - totalCopies;
        totalCopies = newTotal;
    }

    public void restoreAvailableCopies(int available) {
        if (available < 0 || available > totalCopies) {
            throw new IllegalArgumentException("Available copies must be between 0 and total copies.");
        }
        this.availableCopies = available;
    }

    public void checkOut() {
        if (availableCopies <= 0) {
            throw new IllegalStateException("No copies available.");
        }
        availableCopies--;
    }

    public void checkIn() {
        if (availableCopies >= totalCopies) {
            throw new IllegalStateException("All copies are already in the library.");
        }
        availableCopies++;
    }
}
