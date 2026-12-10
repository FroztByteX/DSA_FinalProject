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
        super("Student", student, 1200, 680, onLogout);

        register(DASHBOARD, new DashboardPanel(student, controller));
        register(CATALOG, new CatalogPanel(student, controller));
        register(BORROW, new BorrowBooksPanel(student, controller));
        register(MY_BORROWED, new MyBorrowedPanel(student, controller));
        register(HISTORY, new TransactionHistoryPanel(student, controller));
        navigateTo(DASHBOARD);
    }
}
