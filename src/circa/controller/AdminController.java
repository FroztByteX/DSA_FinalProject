package circa.controller;

import circa.model.Book;
import circa.model.BorrowRecord;
import circa.model.BorrowRequest;
import circa.model.RequestStatus;
import circa.performance.OperationComplexity;
import circa.performance.PerformanceTracker;
import circa.performance.RunStats;
import circa.model.Student;
import circa.service.BookService;
import circa.service.BookSort;
import circa.service.BorrowingService;
import circa.service.LibraryException;
import circa.service.RecordDateField;
import circa.service.RecordSort;
import circa.service.UserService;
import java.time.LocalDate;

public class AdminController {
    private final BookService bookService;
    private final BorrowingService borrowingService;
    private final UserService userService;
    private final PerformanceTracker tracker = new PerformanceTracker();

    public AdminController(BookService bookService, BorrowingService borrowingService, UserService userService) {
        this.bookService = bookService;
        this.borrowingService = borrowingService;
        this.userService = userService;
    }

    public Book[] searchInventory(String keyword, BookSort sort, LocalDate releasedFrom, LocalDate releasedTo) {
        return tracker.measure("Book search", OperationComplexity.BOOK_SEARCH, () -> bookService.search(keyword, null, sort, releasedFrom, releasedTo),
                found -> found.length);
    }

    public Result<Void> addBook(String id, String title, String author, String isbn, String category, int copies,
                                LocalDate releaseDate) {
        try {
            bookService.addBook(id, title, author, isbn, category, copies, releaseDate);
            return Result.ok("Book added.", null);
        } catch (LibraryException e) {
            return Result.fail(e.getMessage());
        }
    }

    public Result<Void> updateBook(String id, String title, String author, String isbn, String category, int copies,
                                   LocalDate releaseDate) {
        try {
            bookService.updateBook(id, title, author, isbn, category, copies, releaseDate);
            return Result.ok("Book updated.", null);
        } catch (LibraryException e) {
            return Result.fail(e.getMessage());
        }
    }

    public Book findBook(String id) {
        return bookService.findById(id);
    }

    public void setMoreDetails(String id, String synopsis, String publisher, String language, String pages) {
        bookService.setMoreDetails(id, synopsis, publisher, language, pages);
    }

    public Result<Void> setCover(String id, java.io.File picture) {
        try {
            bookService.setCover(id, picture);
            return Result.ok("Picture saved.", null);
        } catch (LibraryException e) {
            return Result.fail(e.getMessage());
        }
    }

    public Result<Void> deleteBook(String id) {
        try {
            bookService.deleteBook(id);
            return Result.ok("Book deleted.", null);
        } catch (LibraryException e) {
            return Result.fail(e.getMessage());
        }
    }

    public Student[] students() {
        return userService.listStudents();
    }

    public Student[] searchStudents(String keyword) {
        return tracker.measure("Student search", OperationComplexity.STUDENT_SEARCH, () -> userService.searchStudents(keyword), found -> found.length);
    }

      
    public RunStats lastRun() {
        return tracker.last();
    }

    public int activeLoanCount(Student student) {
        return borrowingService.countActiveLoans(student.getId());
    }

    public Result<Student> addStudent(String id, String name, String password) {
        try {
            Student student = userService.registerStudent(id, name, password);
            return Result.ok("Student added.", student);
        } catch (LibraryException e) {
            return Result.fail(e.getMessage());
        }
    }

    public Result<Void> resetPassword(String studentId, String newPassword) {
        try {
            userService.resetPassword(studentId, newPassword);
            return Result.ok("Password reset.", null);
        } catch (LibraryException e) {
            return Result.fail(e.getMessage());
        }
    }

    public Result<Void> removeStudent(String studentId) {
        try {
            userService.removeStudent(studentId);
            return Result.ok("Student removed.", null);
        } catch (LibraryException e) {
            return Result.fail(e.getMessage());
        }
    }

    public BorrowRecord[] allRecords(RecordSort sort, RecordDateField field, LocalDate from, LocalDate to,
                                     boolean dueTodayOnly) {
        return tracker.measure("Record filter and sort", OperationComplexity.RECORD_FILTER_SORT,
                () -> borrowingService.allRecords(sort, field, from, to, dueTodayOnly), found -> found.length);
    }

    public BorrowRecord[] activeRecords(RecordSort sort, LocalDate dueFrom, LocalDate dueTo, boolean dueTodayOnly) {
        return tracker.measure("Record filter and sort", OperationComplexity.RECORD_FILTER_SORT,
                () -> borrowingService.activeRecords(sort, dueFrom, dueTo, dueTodayOnly), found -> found.length);
    }

      
    public BorrowRecord[] searchActiveRecords(String keyword, RecordSort sort, LocalDate dueFrom, LocalDate dueTo,
                                              boolean dueTodayOnly) {
        return tracker.measure("Return search", OperationComplexity.RETURN_SEARCH,
                () -> borrowingService.searchActiveRecords(keyword, sort, dueFrom, dueTo, dueTodayOnly),
                found -> found.length);
    }

    public Result<BorrowRecord> issueBook(String studentId, String bookId) {
        try {
            BorrowRecord record = borrowingService.borrow(studentId, bookId);
            return Result.ok("Issued \"" + record.getBook().getTitle() + "\" to " + record.getStudent().getId()
                    + ". Due on " + record.getDueDate() + ".", record);
        } catch (LibraryException e) {
            return Result.fail(e.getMessage());
        }
    }

      
    public BorrowRequest[] borrowRequests(RequestStatus status) {
        return tracker.measure("Request filter", OperationComplexity.REQUEST_FILTER, () -> borrowingService.requests(status), found -> found.length);
    }

    public int pendingRequestCount() {
        return borrowingService.countPendingRequests();
    }

    public Result<BorrowRecord> approveRequest(int requestId) {
        try {
            BorrowRecord record = borrowingService.approveRequest(requestId);
            return Result.ok("Approved. \"" + record.getBook().getTitle() + "\" was issued to "
                    + record.getStudent().getId() + ". Due on " + record.getDueDate() + ".", record);
        } catch (LibraryException e) {
            return Result.fail(e.getMessage());
        }
    }

    public Result<Void> rejectRequest(int requestId, String reason) {
        try {
            borrowingService.rejectRequest(requestId, reason);
            return Result.ok("Request rejected.", null);
        } catch (LibraryException e) {
            return Result.fail(e.getMessage());
        }
    }

    public Result<BorrowRecord> processReturn(int recordId) {
        try {
            BorrowRecord record = borrowingService.returnBook(recordId);
            return Result.ok("Return processed for \"" + record.getBook().getTitle() + "\".", record);
        } catch (LibraryException e) {
            return Result.fail(e.getMessage());
        }
    }

    public Result<String> undoLast() {
        try {
            return Result.ok("Undone: " + borrowingService.undoLast(), null);
        } catch (LibraryException e) {
            return Result.fail(e.getMessage());
        }
    }

    public String[] recentActions() {
        return borrowingService.recentActions();
    }
}
