package circa.model;

import java.time.LocalDate;

  
public class BorrowRequest {
    private final int id;
    private final Book book;
    private final Student student;
    private final LocalDate requestDate;
    private final String purpose;
    private RequestStatus status = RequestStatus.PENDING;
    private LocalDate decisionDate;
    private String decisionNote = "";

    public BorrowRequest(int id, Book book, Student student, LocalDate requestDate, String purpose) {
        this.id = id;
        this.book = book;
        this.student = student;
        this.requestDate = requestDate;
        this.purpose = purpose == null ? "" : purpose.trim();
    }

    public int getId() {
        return id;
    }

    public Book getBook() {
        return book;
    }

    public Student getStudent() {
        return student;
    }

    public LocalDate getRequestDate() {
        return requestDate;
    }

    public String getPurpose() {
        return purpose;
    }

    public RequestStatus getStatus() {
        return status;
    }

    public LocalDate getDecisionDate() {
        return decisionDate;
    }

    public String getDecisionNote() {
        return decisionNote;
    }

    public boolean isPending() {
        return status == RequestStatus.PENDING;
    }

    public void approve(LocalDate date) {
        decide(RequestStatus.APPROVED, date, "");
    }

    public void reject(LocalDate date, String note) {
        decide(RequestStatus.REJECTED, date, note);
    }

    public void cancel(LocalDate date) {
        decide(RequestStatus.CANCELLED, date, "");
    }

      
    public void reopen() {
        status = RequestStatus.PENDING;
        decisionDate = null;
        decisionNote = "";
    }

      
    public void restore(RequestStatus savedStatus, LocalDate date, String note) {
        status = savedStatus;
        decisionDate = date;
        decisionNote = note == null ? "" : note;
    }

    private void decide(RequestStatus newStatus, LocalDate date, String note) {
        status = newStatus;
        decisionDate = date;
        decisionNote = note == null ? "" : note.trim();
    }
}
