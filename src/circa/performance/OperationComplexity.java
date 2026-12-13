package circa.performance;

public enum OperationComplexity {
    BOOK_SEARCH("O(n*k + k log k)",
            "n = books in the catalog (title tree traversal), k = books matched "
                    + "(duplicate check per match, then merge sort). Worst case O(n^2) when almost every book matches. "
                    + "An exact Book ID is found first in O(1) through the hash table."),
    STUDENT_SEARCH("O(n + k log k)",
            "n = registered users scanned once, k = students matched and merge sorted by ID."),
    RECORD_FILTER_SORT("O(n + k log k)",
            "n = borrowing records scanned once for the date and due-today filter, "
                    + "k = records kept and merge sorted."),
    RETURN_SEARCH("O(n + k log k)",
            "n = active borrowing records scanned once for the date filter and keyword match, "
                    + "k = records matched and merge sorted."),
    REQUEST_FILTER("O(n + k log k)",
            "n = borrow requests scanned once for the status filter, k = requests kept and merge sorted."),
    TRANSACTION_SORT("O(n log n)",
            "n = transactions in the student's history (copied to an array, then merge sorted).");

    private final String notation;
    private final String explanation;

    OperationComplexity(String notation, String explanation) {
        this.notation = notation;
        this.explanation = explanation;
    }

    public String getNotation() {
        return notation;
    }

    public String getExplanation() {
        return explanation;
    }
}
