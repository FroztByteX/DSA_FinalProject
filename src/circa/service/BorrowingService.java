package circa.service;

import circa.model.Book;
import circa.model.BorrowRecord;
import circa.model.BorrowRequest;
import circa.model.RequestStatus;
import circa.model.Student;
import circa.model.Transaction;
import circa.model.TransactionType;
import circa.repository.BookRepository;
import circa.repository.BorrowRecordRepository;
import circa.repository.BorrowRequestRepository;
import circa.repository.TransactionRepository;
import circa.repository.UserRepository;
import circa.storage.DataStore;
import circa.structures.MergeSort;
import circa.structures.MyLinkedList;
import circa.undo.BorrowAction;
import circa.undo.ReserveAction;
import circa.undo.ReturnAction;
import circa.undo.UndoManager;
import circa.undo.UndoableAction;
import java.time.LocalDate;

public class BorrowingService {
    public static final int LOAN_DAYS = 7;
    public static final int MAX_ACTIVE_LOANS = 5;
    public static final int MAX_RESERVATIONS = 3;
    public static final int MIN_PURPOSE_LENGTH = 5;
    public static final int MAX_PURPOSE_LENGTH = 200;

    private final BookRepository books;
    private final UserRepository users;
    private final BorrowRecordRepository records;
    private final BorrowRequestRepository requests;
    private final TransactionRepository transactions;
    private final UndoManager undoManager;
    private final DataStore store;

    public BorrowingService(BookRepository books, UserRepository users, BorrowRecordRepository records,
                            BorrowRequestRepository requests, TransactionRepository transactions,
                            UndoManager undoManager, DataStore store) {
        this.store = store;
        this.books = books;
        this.users = users;
        this.records = records;
        this.requests = requests;
        this.transactions = transactions;
        this.undoManager = undoManager;
    }

    private Student requireStudent(String studentId) throws LibraryException {
        Student student = users.findStudent(studentId);
        if (student == null) {
            throw new LibraryException("Student not found.");
        }
        return student;
    }

    private Book requireBook(String bookId) throws LibraryException {
        Book book = books.findById(bookId);
        if (book == null) {
            throw new LibraryException("Book not found.");
        }
        return book;
    }

    private Transaction log(TransactionType type, Book book, Student student) {
        Transaction transaction = new Transaction(transactions.nextId(), type, book, student, LocalDate.now());
        transactions.save(transaction);
        student.getHistory().addLast(transaction);
        return transaction;
    }

    private BorrowRecord activeLoan(Student student, Book book) {
        for (BorrowRecord record : records.findByStudent(student.getId())) {
            if (!record.isReturned() && record.getBook() == book) {
                return record;
            }
        }
        return null;
    }

      
    private String borrowProblem(Student student, Book book) {
        if (activeLoan(student, book) != null) {
            return "You already borrowed this book.";
        }
        String restriction = borrowRestriction(student.getId());
        if (restriction != null) {
            return restriction;
        }
        if (!book.isAvailable()) {
            return "No copies are available right now. You can reserve this book.";
        }
        if (!book.getReservations().isEmpty() && !book.getReservations().peek().equals(student.getId())) {
            return "This book is on hold for the next student in the reservation queue.";
        }
        return null;
    }

      
    public BorrowRecord borrow(String studentId, String bookId) throws LibraryException {
        return borrow(requireStudent(studentId), requireBook(bookId), null);
    }

    private BorrowRecord borrow(Student student, Book book, BorrowRequest request) throws LibraryException {
        String problem = borrowProblem(student, book);
        if (problem != null) {
            throw new LibraryException(problem);
        }
        boolean fromQueue = false;
        if (!book.getReservations().isEmpty()) {
            book.getReservations().dequeue();
            fromQueue = true;
        }
        book.checkOut();
        LocalDate today = LocalDate.now();
        BorrowRecord record = new BorrowRecord(records.nextId(), book, student, today, today.plusDays(LOAN_DAYS));
        records.save(record);
        if (request != null) {
            request.approve(today);
        }
        Transaction transaction = log(TransactionType.BORROW, book, student);
        undoManager.record(new BorrowAction(student, book, transaction, transactions, record, records, fromQueue,
                request));
        store.save();
        return record;
    }

    

    private BorrowRequest requireRequest(int requestId) throws LibraryException {
        BorrowRequest request = requests.findById(requestId);
        if (request == null) {
            throw new LibraryException("Borrow request not found.");
        }
        return request;
    }

      
    public void checkBorrowRequest(String studentId, String bookId) throws LibraryException {
        Student student = requireStudent(studentId);
        Book book = requireBook(bookId);
        String problem = borrowProblem(student, book);
        if (problem != null) {
            throw new LibraryException(problem);
        }
        for (BorrowRequest request : requests.findByStudent(student.getId())) {
            if (request.isPending() && request.getBook() == book) {
                throw new LibraryException("You already have a pending request for this book.");
            }
        }
        if (countActiveLoans(student.getId()) + countPendingRequests(student.getId()) >= MAX_ACTIVE_LOANS) {
            throw new LibraryException("Limit reached: books you hold plus requests waiting for approval cannot be "
                    + "more than " + MAX_ACTIVE_LOANS + ".");
        }
    }

    public BorrowRequest submitBorrowRequest(String studentId, String bookId, String purpose)
            throws LibraryException {
        if (purpose == null || purpose.trim().length() < MIN_PURPOSE_LENGTH) {
            throw new LibraryException("Please write why you need the book (at least " + MIN_PURPOSE_LENGTH
                    + " characters).");
        }
        if (purpose.trim().length() > MAX_PURPOSE_LENGTH) {
            throw new LibraryException("The purpose is too long (maximum " + MAX_PURPOSE_LENGTH + " characters).");
        }
        checkBorrowRequest(studentId, bookId);
        BorrowRequest request = new BorrowRequest(requests.nextId(), requireBook(bookId), requireStudent(studentId),
                LocalDate.now(), purpose);
        requests.save(request);
        store.save();
        return request;
    }

      
    public BorrowRecord approveRequest(int requestId) throws LibraryException {
        BorrowRequest request = requireRequest(requestId);
        if (!request.isPending()) {
            throw new LibraryException("This request was already " + request.getStatus().toString().toLowerCase()
                    + ".");
        }
        if (books.findById(request.getBook().getId()) != request.getBook()
                || users.findStudent(request.getStudent().getId()) != request.getStudent()) {
            throw new LibraryException("The book or the student no longer exists. Reject this request.");
        }
        try {
            return borrow(request.getStudent(), request.getBook(), request);
        } catch (LibraryException e) {
            throw new LibraryException("Cannot approve: " + e.getMessage() + " You can reject the request instead.");
        }
    }

    public void rejectRequest(int requestId, String reason) throws LibraryException {
        BorrowRequest request = requireRequest(requestId);
        if (!request.isPending()) {
            throw new LibraryException("This request was already " + request.getStatus().toString().toLowerCase()
                    + ".");
        }
        request.reject(LocalDate.now(), reason);
        store.save();
    }

    public void cancelBorrowRequest(String studentId, int requestId) throws LibraryException {
        BorrowRequest request = requireRequest(requestId);
        if (!request.getStudent().getId().equals(requireStudent(studentId).getId())) {
            throw new LibraryException("This is not your request.");
        }
        if (!request.isPending()) {
            throw new LibraryException("Only a pending request can be cancelled.");
        }
        request.cancel(LocalDate.now());
        store.save();
    }

    public int countPendingRequests(String studentId) {
        int count = 0;
        for (BorrowRequest request : requests.findByStudent(studentId)) {
            if (request.isPending()) {
                count++;
            }
        }
        return count;
    }

    public int countPendingRequests() {
        return requests.findByStatus(RequestStatus.PENDING).size();
    }

      
    public BorrowRequest[] requests(RequestStatus status) {
        return sortRequests(requests.findByStatus(status), status == RequestStatus.PENDING);
    }

    public BorrowRequest[] requestsOf(String studentId) {
        return sortRequests(requests.findByStudent(studentId), false);
    }

    private BorrowRequest[] sortRequests(MyLinkedList<BorrowRequest> list, boolean oldestFirst) {
        BorrowRequest[] array = list.toArray(new BorrowRequest[0]);
        MergeSort.sort(array, oldestFirst ? RequestSort.OLDEST : RequestSort.NEWEST);
        return array;
    }

    public BorrowRecord returnBook(int recordId) throws LibraryException {
        BorrowRecord record = records.findById(recordId);
        if (record == null) {
            throw new LibraryException("Borrow record not found.");
        }
        if (record.isReturned()) {
            throw new LibraryException("This book was already returned.");
        }
        record.markReturned(LocalDate.now());
        record.getBook().checkIn();
        Transaction transaction = log(TransactionType.RETURN, record.getBook(), record.getStudent());
        undoManager.record(new ReturnAction(record.getStudent(), record.getBook(), transaction, transactions, record));
        store.save();
        return record;
    }

    public int reserve(String studentId, String bookId) throws LibraryException {
        Student student = requireStudent(studentId);
        Book book = requireBook(bookId);
        if (book.isAvailable() && book.getReservations().isEmpty()) {
            throw new LibraryException("This book is available. Borrow it instead.");
        }
        if (activeLoan(student, book) != null) {
            throw new LibraryException("You currently have this book.");
        }
        if (book.getReservations().contains(student.getId())) {
            throw new LibraryException("You are already in the reservation queue for this book.");
        }
        if (countPendingReservations(student.getId()) >= MAX_RESERVATIONS) {
            throw new LibraryException("Reservation limit reached (" + MAX_RESERVATIONS
                    + " books). Cancel a pending request first.");
        }
        book.getReservations().enqueue(student.getId());
        Transaction transaction = log(TransactionType.RESERVE, book, student);
        undoManager.record(new ReserveAction(student, book, transaction, transactions));
        store.save();
        return book.getReservations().positionOf(student.getId());
    }

    public void cancelReservation(String studentId, String bookId) throws LibraryException {
        Student student = requireStudent(studentId);
        Book book = requireBook(bookId);
        if (!book.getReservations().remove(student.getId())) {
            throw new LibraryException("No reservation found for this book.");
        }
        store.save();
    }

    public String undoLast() throws LibraryException {
        UndoableAction action = undoManager.popLast();
        if (action == null) {
            throw new LibraryException("Nothing to undo.");
        }
        try {
            action.undo();
        } catch (IllegalStateException e) {
            throw new LibraryException("Cannot undo: " + e.getMessage());
        }
        store.save();
        return action.describe();
    }

    public String[] recentActions() {
        return undoManager.recentDescriptions();
    }

    public int countActiveLoans(String studentId) {
        int count = 0;
        for (BorrowRecord record : records.findByStudent(studentId)) {
            if (!record.isReturned()) {
                count++;
            }
        }
        return count;
    }

    public int countOverdue(String studentId) {
        int count = 0;
        LocalDate today = LocalDate.now();
        for (BorrowRecord record : records.findByStudent(studentId)) {
            if (record.isOverdue(today)) {
                count++;
            }
        }
        return count;
    }

    public int countDueToday(String studentId) {
        return dueTodayOf(studentId).length;
    }

    public BorrowRecord[] dueTodayOf(String studentId) {
        MyLinkedList<BorrowRecord> result = new MyLinkedList<>();
        LocalDate today = LocalDate.now();
        for (BorrowRecord record : records.findByStudent(studentId)) {
            if (record.isDueToday(today)) {
                result.add(record);
            }
        }
        return sortRecords(result, RecordSort.OLDEST);
    }

     


 
    public String borrowRestriction(String studentId) {
        int overdue = countOverdue(studentId);
        if (overdue > 0) {
            return "Borrowing is blocked: " + overdue + " book" + (overdue == 1 ? " is" : "s are")
                    + " overdue. Please return " + (overdue == 1 ? "it" : "them") + " first.";
        }
        if (countActiveLoans(studentId) >= MAX_ACTIVE_LOANS) {
            return "Borrowing limit reached (" + MAX_ACTIVE_LOANS + " books at a time). Return a book first.";
        }
        return null;
    }

    public int countPendingReservations(String studentId) {
        int count = 0;
        for (Book book : books.findAll()) {
            if (book.getReservations().contains(studentId)) {
                count++;
            }
        }
        return count;
    }

    public BorrowRecord[] activeLoansOf(String studentId) {
        MyLinkedList<BorrowRecord> result = new MyLinkedList<>();
        for (BorrowRecord record : records.findByStudent(studentId)) {
            if (!record.isReturned()) {
                result.add(record);
            }
        }
        return sortRecords(result, RecordSort.OLDEST);
    }

    public BorrowRecord[] returnedHistoryOf(String studentId) {
        MyLinkedList<BorrowRecord> result = new MyLinkedList<>();
        for (BorrowRecord record : records.findByStudent(studentId)) {
            if (record.isReturned()) {
                result.add(record);
            }
        }
        return sortRecords(result, RecordSort.NEWEST);
    }

    public BorrowRecord[] allRecords(RecordSort sort) {
        MyLinkedList<BorrowRecord> result = new MyLinkedList<>();
        for (BorrowRecord record : records.findAll()) {
            result.add(record);
        }
        return sortRecords(result, sort);
    }

    public BorrowRecord[] allActiveRecords(RecordSort sort) {
        return sortRecords(records.findActive(), sort);
    }

      
    public BorrowRecord[] allRecords(RecordSort sort, RecordDateField field, LocalDate from, LocalDate to,
                                     boolean dueTodayOnly) {
        return sortRecords(filterRecords(records.findAll(), field, from, to, dueTodayOnly), sort);
    }

      
    public BorrowRecord[] activeRecords(RecordSort sort, LocalDate dueFrom, LocalDate dueTo,
                                        boolean dueTodayOnly) {
        return sortRecords(filterRecords(records.findActive(), RecordDateField.DUE, dueFrom, dueTo, dueTodayOnly),
                sort);
    }

      
    public BorrowRecord[] searchActiveRecords(String keyword, RecordSort sort, LocalDate dueFrom, LocalDate dueTo,
                                              boolean dueTodayOnly) {
        String key = keyword == null ? "" : keyword.trim().toLowerCase();
        MyLinkedList<BorrowRecord> matches = new MyLinkedList<>();
        for (BorrowRecord record : filterRecords(records.findActive(), RecordDateField.DUE, dueFrom, dueTo,
                dueTodayOnly)) {
            if (key.isEmpty() || record.getStudent().getId().toLowerCase().contains(key)
                    || record.getBook().getId().toLowerCase().contains(key)
                    || record.getBook().getTitle().toLowerCase().contains(key)) {
                matches.add(record);
            }
        }
        return sortRecords(matches, sort);
    }

    private MyLinkedList<BorrowRecord> filterRecords(Iterable<BorrowRecord> source, RecordDateField field,
                                                     LocalDate from, LocalDate to, boolean dueTodayOnly) {
        MyLinkedList<BorrowRecord> result = new MyLinkedList<>();
        LocalDate today = LocalDate.now();
        for (BorrowRecord record : source) {
            if (dueTodayOnly && !record.isDueToday(today)) {
                continue;
            }
            if (DateParser.inRange(field.of(record), from, to)) {
                result.add(record);
            }
        }
        return result;
    }

    private BorrowRecord[] sortRecords(MyLinkedList<BorrowRecord> list, RecordSort sort) {
        BorrowRecord[] array = list.toArray(new BorrowRecord[0]);
        MergeSort.sort(array, sort.comparator());
        return array;
    }

    public Book[] pendingReservationsOf(String studentId) {
        MyLinkedList<Book> result = new MyLinkedList<>();
        for (Book book : books.findAll()) {
            if (book.getReservations().contains(studentId)) {
                result.add(book);
            }
        }
        return result.toArray(new Book[0]);
    }

    public Transaction[] transactionsOf(Student student, TransactionSort sort) {
        Transaction[] array = student.getHistory().toArray(new Transaction[0]);
        MergeSort.sort(array, sort.comparator());
        return array;
    }
}
