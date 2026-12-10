package circa.view;

import circa.controller.AdminController;
import circa.model.Librarian;

public class AdminFrame extends BaseFrame {
    public static final String BOOKS = "Manage Books";
    public static final String STUDENTS = "Manage Students / Users";
    public static final String RECORDS = "Manage Borrowing Records";
    public static final String RETURNS = "Manage Returns";

    public AdminFrame(Librarian librarian, AdminController controller, Runnable onLogout) {
        super("Admin", librarian, 1240, 700, onLogout);

        register(BOOKS, new ManageBooksPanel(controller));
        register(STUDENTS, new ManageStudentsPanel(controller));
        register(RECORDS, new ManageBorrowingRecordsPanel(controller));
        register(RETURNS, new ManageReturnsPanel(controller));
        navigateTo(BOOKS);
    }
}
