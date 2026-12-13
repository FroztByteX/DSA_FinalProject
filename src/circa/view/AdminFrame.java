package circa.view;

import circa.controller.AdminController;
import circa.model.Librarian;

public class AdminFrame extends BaseFrame {
    public static final String DASHBOARD = "Dashboard";
    public static final String BOOKS = "Manage Books";
    public static final String STUDENTS = "Manage Students / Users";
    public static final String REQUESTS = "Borrow Requests";
    public static final String RECORDS = "Manage Borrowing Records";
    public static final String RETURNS = "Manage Returns";

    public AdminFrame(Librarian librarian, AdminController controller, Runnable onLogout) {
        super("Admin", librarian, 1240, 760, onLogout);

        register(DASHBOARD, "Overview of today's library activity", new AdminDashboardPanel(librarian, controller, this));
        register(BOOKS, "Add, edit, track and remove books in the inventory", new ManageBooksPanel(controller));
        register(STUDENTS, "Search student accounts, reset passwords or remove students", new ManageStudentsPanel(controller));
        register(REQUESTS, "Review and decide on student borrow requests", new ManageRequestsPanel(controller));
        register(RECORDS, "Issue books and review every borrowing record", new ManageBorrowingRecordsPanel(controller));
        register(RETURNS, "Search active loans and process returned books", new ManageReturnsPanel(controller));

        navigateTo(DASHBOARD);
    }
}
