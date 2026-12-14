package circa.view;

import circa.controller.StudentController;
import circa.model.Student;

public class StudentFrame extends BaseFrame {
    public static final String DASHBOARD = "Dashboard";
    public static final String CATALOG = "Book Catalog";
    public static final String BORROW = "Borrow Books";
    public static final String MY_BORROWED = "My Borrowed Books";
    public static final String HISTORY = "Transaction History";

    public StudentFrame(Student student, StudentController controller, Runnable onLogout) {
        super("Student", student, 1200, 760, onLogout);

        register(DASHBOARD, "Your library at a glance", new DashboardPanel(student, controller, this));
        register(CATALOG, "Search, filter and discover books", new CatalogPanel(student, controller));
        register(BORROW, "Your borrow requests and reservations", new BorrowBooksPanel(student, controller));
        register(MY_BORROWED, "Books you have now and your borrowing history", new MyBorrowedPanel(student, controller));
        register(HISTORY, "Everything you have borrowed, returned or reserved", new TransactionHistoryPanel(student, controller));
        navigateTo(DASHBOARD);
    }
}
