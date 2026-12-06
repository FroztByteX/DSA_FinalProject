package circa.service;

import circa.model.BorrowRecord;
import java.time.LocalDate;

public enum RecordDateField {
    BORROW("Borrow date") {
        @Override
        public LocalDate of(BorrowRecord record) {
            return record.getBorrowDate();
        }
    },
    DUE("Due date") {
        @Override
        public LocalDate of(BorrowRecord record) {
            return record.getDueDate();
        }
    },
    RETURN("Return date") {
        @Override
        public LocalDate of(BorrowRecord record) {
            return record.getReturnDate();
        }
    };

    private final String label;

    RecordDateField(String label) {
        this.label = label;
    }

    public abstract LocalDate of(BorrowRecord record);

    @Override
    public String toString() {
        return label;
    }
}
