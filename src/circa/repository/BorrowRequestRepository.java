package circa.repository;

import circa.model.BorrowRequest;
import circa.model.RequestStatus;
import circa.structures.MyHashTable;
import circa.structures.MyLinkedList;

public class BorrowRequestRepository implements Repository<Integer, BorrowRequest> {
    private final MyHashTable<Integer, BorrowRequest> index = new MyHashTable<>();
    private final MyLinkedList<BorrowRequest> requests = new MyLinkedList<>();
    private int nextId = 1;

    public int nextId() {
        return nextId++;
    }

    @Override
    public void save(BorrowRequest request) {
        if (index.containsKey(request.getId())) {
            return;
        }
        index.put(request.getId(), request);
        requests.add(request);
        nextId = Math.max(nextId, request.getId() + 1);
    }

    @Override
    public BorrowRequest findById(Integer id) {
        return index.get(id);
    }

    @Override
    public boolean deleteById(Integer id) {
        BorrowRequest request = index.remove(id);
        if (request == null) {
            return false;
        }
        requests.remove(request);
        return true;
    }

    @Override
    public Iterable<BorrowRequest> findAll() {
        return requests;
    }

    public MyLinkedList<BorrowRequest> findByStudent(String studentId) {
        MyLinkedList<BorrowRequest> result = new MyLinkedList<>();
        for (BorrowRequest request : requests) {
            if (request.getStudent().getId().equals(studentId)) {
                result.add(request);
            }
        }
        return result;
    }

      
    public MyLinkedList<BorrowRequest> findByStatus(RequestStatus status) {
        MyLinkedList<BorrowRequest> result = new MyLinkedList<>();
        for (BorrowRequest request : requests) {
            if (status == null || request.getStatus() == status) {
                result.add(request);
            }
        }
        return result;
    }

    @Override
    public int count() {
        return requests.size();
    }
}
