package circa.service;

import circa.model.BorrowRequest;
import java.util.Comparator;

  
final class RequestSort {
    static final Comparator<BorrowRequest> OLDEST = Comparator.comparingInt((BorrowRequest r) -> r.getId());
    static final Comparator<BorrowRequest> NEWEST = OLDEST.reversed();

    private RequestSort() {
    }
}
