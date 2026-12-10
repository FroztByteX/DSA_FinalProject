package circa.service;

import circa.model.Book;
import circa.repository.BookRepository;
import circa.storage.DataStore;
import circa.structures.MergeSort;
import circa.structures.MyHashTable;
import circa.structures.MyLinkedList;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class BookService {
    private static final DateTimeFormatter US_DATE = DateTimeFormatter.ofPattern("MM/dd/yyyy");

    private final BookRepository books;
    private final DataStore store;

    public BookService(BookRepository books, DataStore store) {
        this.books = books;
        this.store = store;
    }

    public Book findById(String id) {
        return books.findById(id);
    }

    public Book[] search(String keyword, String category, BookSort sort) {
        return search(keyword, category, sort, null, null);
    }

    /** Searches by keyword and category, optionally limited to books released between from and to. */
    public Book[] search(String keyword, String category, BookSort sort, LocalDate releasedFrom,
                         LocalDate releasedTo) {
        String key = keyword == null ? "" : keyword.trim().toLowerCase();
        boolean anyCategory = category == null || category.isBlank();
        MyLinkedList<Book> matches = new MyLinkedList<>();
        if (!key.isEmpty()) {
            Book exact = books.findById(key);
            if (exact != null && (anyCategory || exact.getCategory().equalsIgnoreCase(category))
                    && DateParser.inRange(exact.getReleaseDate(), releasedFrom, releasedTo)) {
                matches.add(exact);
            }
        }
        for (Book book : books.findAllByTitle()) {
            if (!anyCategory && !book.getCategory().equalsIgnoreCase(category)) {
                continue;
            }
            if (!DateParser.inRange(book.getReleaseDate(), releasedFrom, releasedTo)) {
                continue;
            }
            if (matchesKeyword(book, key) && !contains(matches, book)) {
                matches.add(book);
            }
        }
        Book[] result = matches.toArray(new Book[0]);
        if (sort != null && sort != BookSort.TITLE) {
            MergeSort.sort(result, sort.comparator());
        } else {
            MergeSort.sort(result, BookSort.TITLE.comparator());
        }
        return result;
    }

    private boolean contains(MyLinkedList<Book> list, Book book) {
        for (Book b : list) {
            if (b == book) {
                return true;
            }
        }
        return false;
    }

    private boolean matchesKeyword(Book book, String key) {
        return key.isEmpty()
                || book.getId().toLowerCase().contains(key)
                || book.getTitle().toLowerCase().contains(key)
                || book.getAuthor().toLowerCase().contains(key)
                || book.getIsbn().toLowerCase().contains(key)
                || book.getCategory().toLowerCase().contains(key)
                || matchesReleaseDate(book, key);
    }

    /** A keyword such as 2019, 2019-05 or 05/14 finds books by release date. */
    private boolean matchesReleaseDate(Book book, String key) {
        LocalDate date = book.getReleaseDate();
        return date != null && (date.toString().contains(key) || US_DATE.format(date).contains(key));
    }

    public String[] categories() {
        MyHashTable<String, String> seen = new MyHashTable<>();
        MyLinkedList<String> names = new MyLinkedList<>();
        for (Book book : books.findAll()) {
            String key = book.getCategory().toLowerCase();
            if (!seen.containsKey(key)) {
                seen.put(key, book.getCategory());
                names.add(book.getCategory());
            }
        }
        String[] result = names.toArray(new String[0]);
        MergeSort.sort(result, String.CASE_INSENSITIVE_ORDER);
        return result;
    }

    public Book[] recentlyAdded(int count) {
        return books.findMostRecent(count);
    }

    public int countAvailableCopies() {
        int total = 0;
        for (Book book : books.findAll()) {
            total += book.getAvailableCopies();
        }
        return total;
    }

    public void addBook(String id, String title, String author, String isbn, String category, int copies,
                        LocalDate releaseDate) throws LibraryException {
        validate(id, title, author, category, copies, releaseDate);
        if (books.findById(id) != null) {
            throw new LibraryException("A book with ID " + id.trim().toUpperCase() + " already exists.");
        }
<<<<<<< HEAD
        books.save(new Book(id, title, author, isbn, category, copies, releaseDate));
=======
        Book book = new Book(id, title, author, isbn, category, copies, releaseDate);
        book.setAddedAt(java.time.LocalDateTime.now());
        books.save(book);
>>>>>>> a821a9f (90% changes)
        store.save();
    }

    public void updateBook(String id, String title, String author, String isbn, String category, int copies,
                           LocalDate releaseDate) throws LibraryException {
        validate(id, title, author, category, copies, releaseDate);
        Book book = books.findById(id);
        if (book == null) {
            throw new LibraryException("Book not found.");
        }
        try {
            book.updateTotalCopies(copies);
        } catch (IllegalArgumentException e) {
            throw new LibraryException(e.getMessage());
        }
        book.updateDetails(title, author, isbn, category, releaseDate);
        books.reindex();
        store.save();
    }

<<<<<<< HEAD
=======
    public void setMoreDetails(String id, String synopsis, String publisher, String language, String pages) {
        books.findById(id).setMoreDetails(synopsis, publisher, language, pages);
        store.save();
    }

    /** Copies the picture into data/covers so it still shows if the original file is moved. */
    public void setCover(String id, java.io.File picture) throws LibraryException {
        Book book = books.findById(id);
        String name = picture.getName();
        String extension = name.substring(name.lastIndexOf('.') + 1).toLowerCase();
        try {
            if (javax.imageio.ImageIO.read(picture) == null) {
                throw new LibraryException("That file is not a picture. Choose a PNG, JPG or GIF.");
            }
            java.nio.file.Path folder = java.nio.file.Paths.get("data", "covers");
            java.nio.file.Files.createDirectories(folder);
            java.nio.file.Path copy = folder.resolve(System.nanoTime() + "." + extension);
            java.nio.file.Files.copy(picture.toPath(), copy);
            book.setCoverPath("data/covers/" + copy.getFileName());
        } catch (java.io.IOException e) {
            throw new LibraryException("Could not save the picture: " + e.getMessage());
        }
        store.save();
    }

>>>>>>> a821a9f (90% changes)
    public void deleteBook(String id) throws LibraryException {
        Book book = books.findById(id);
        if (book == null) {
            throw new LibraryException("Book not found.");
        }
        if (book.getBorrowedCopies() > 0) {
            throw new LibraryException("Cannot delete a book that still has borrowed copies.");
        }
        books.deleteById(id);
        store.save();
    }

    private void validate(String id, String title, String author, String category, int copies,
                          LocalDate releaseDate) throws LibraryException {
        if (id == null || id.isBlank() || title == null || title.isBlank()
                || author == null || author.isBlank() || category == null || category.isBlank()) {
            throw new LibraryException("Book ID, title, author and category are required.");
        }
        if (copies < 1) {
            throw new LibraryException("Copies must be at least 1.");
        }
        if (releaseDate != null && releaseDate.isAfter(LocalDate.now())) {
            throw new LibraryException("Release date cannot be in the future.");
        }
    }
}
