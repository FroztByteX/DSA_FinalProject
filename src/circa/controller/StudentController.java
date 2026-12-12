package circa.controller;

import circa.model.Book;
import circa.model.BorrowRecord;
import circa.model.BorrowRequest;
import circa.model.Student;
import circa.model.Transaction;
import circa.performance.OperationComplexity;
import circa.performance.PerformanceTracker;
import circa.performance.RunStats;
import circa.service.BookService;
import circa.service.BookSort;
import circa.service.BorrowingService;
import circa.service.LibraryException;
import circa.service.TransactionSort;
import java.time.LocalDate;

public class StudentController {
    private final BookService bookService;
    private final BorrowingService borrowingService;
    private final PerformanceTracker tracker = new PerformanceTracker();

    public StudentController(BookService bookService, BorrowingService borrowingService) {
        this.bookService = bookService;
        this.borrowingService = borrowingService;
    }

    public Book[] searchBooks(String keyword, String category, BookSort sort, LocalDate releasedFrom,
                              LocalDate releasedTo) {
        return tracker.measure("Book search", OperationComplexity.BOOK_SEARCH,
                () -> bookService.search(keyword, category, sort, releasedFrom, releasedTo), found -> found.length);
    }

      
    public RunStats lastRun() {
        return tracker.last();
    }

    public String[] categories() {
        return bookService.categories();
    }

    public Book[] recentBooks(int count) {
        return bookService.recentlyAdded(count);
    }

    public Book findBook(String bookId) {
        return bookService.findById(bookId);
    }

    public int totalAvailableCopies() {
        return bookService.countAvailableCopies();
    }

    public int activeLoanCount(Student student) {
        return borrowingService.countActiveLoans(student.getId());
    }

    public int overdueCount(Student student) {
        return borrowingService.countOverdue(student.getId());
    }

    public int dueTodayCount(Student student) {
        return borrowingService.countDueToday(student.getId());
    }

    public BorrowRecord[] dueToday(Student student) {
        return borrowingService.dueTodayOf(student.getId());
    }

      
    public String borrowRestriction(Student student) {
        return borrowingService.borrowRestriction(student.getId());
    }

    public int maxActiveLoans() {
        return BorrowingService.MAX_ACTIVE_LOANS;
    }

    public int maxReservations() {
        return BorrowingService.MAX_RESERVATIONS;
    }

    public int maxPurposeLength() {
        return BorrowingService.MAX_PURPOSE_LENGTH;
    }

    public int loanDays() {
        return BorrowingService.LOAN_DAYS;
    }

      
    public int pendingRequestCount(Student student) {
        return borrowingService.countPendingRequests(student.getId());
    }

      
    public String borrowRequestProblem(Student student, String bookId) {
        try {
            borrowingService.checkBorrowRequest(student.getId(), bookId);
            return null;
        } catch (LibraryException e) {
            return e.getMessage();
        }
    }

      
    public Result<BorrowRequest> submitBorrowRequest(Student student, String bookId, String purpose) {
        try {
            BorrowRequest request = borrowingService.submitBorrowRequest(student.getId(), bookId, purpose);
            return Result.ok("Request #" + request.getId() + " for \"" + request.getBook().getTitle()
                    + "\" was sent to the librarian. You can follow its status in Borrow Books.", request);
        } catch (LibraryException e) {
            return Result.fail(e.getMessage());
        }
    }

    public BorrowRequest[] myBorrowRequests(Student student) {
        return borrowingService.requestsOf(student.getId());
    }

    public Result<Void> cancelBorrowRequest(Student student, int requestId) {
        try {
            borrowingService.cancelBorrowRequest(student.getId(), requestId);
            return Result.ok("Borrow request cancelled.", null);
        } catch (LibraryException e) {
            return Result.fail(e.getMessage());
        }
    }

    public Result<Integer> reserve(Student student, String bookId) {
        try {
            int position = borrowingService.reserve(student.getId(), bookId);
            return Result.ok("Reservation placed. Your position in the queue: " + position + ".", position);
        } catch (LibraryException e) {
            return Result.fail(e.getMessage());
        }
    }

    public Result<Void> cancelReservation(Student student, String bookId) {
        try {
            borrowingService.cancelReservation(student.getId(), bookId);
            return Result.ok("Reservation cancelled.", null);
        } catch (LibraryException e) {
            return Result.fail(e.getMessage());
        }
    }

    public Result<BorrowRecord> returnBook(int recordId) {
        try {
            BorrowRecord record = borrowingService.returnBook(recordId);
            return Result.ok("Returned \"" + record.getBook().getTitle() + "\".", record);
        } catch (LibraryException e) {
            return Result.fail(e.getMessage());
        }
    }

    public BorrowRecord[] activeLoans(Student student) {
        return borrowingService.activeLoansOf(student.getId());
    }

    public BorrowRecord[] returnedHistory(Student student) {
        return borrowingService.returnedHistoryOf(student.getId());
    }

    public Book[] pendingReservations(Student student) {
        return borrowingService.pendingReservationsOf(student.getId());
    }

    public int queuePosition(Student student, Book book) {
        return book.getReservations().positionOf(student.getId());
    }

    public Transaction[] transactions(Student student, TransactionSort sort) {
        return tracker.measure("Transaction sort", OperationComplexity.TRANSACTION_SORT, () -> borrowingService.transactionsOf(student, sort),
                found -> found.length);
    }

    public void resetHistoryCursor(Student student) {
        student.getHistory().moveToLast();
    }

    public boolean moveHistoryPrevious(Student student) {
        return student.getHistory().moveToPrevious();
    }

    public boolean moveHistoryNext(Student student) {
        return student.getHistory().moveToNext();
    }

    public Transaction currentTransaction(Student student) {
        return student.getHistory().current();
    }

    public int historyPosition(Student student) {
        return student.getHistory().currentPosition();
    }

    public int historySize(Student student) {
        return student.getHistory().size();
    }
}
