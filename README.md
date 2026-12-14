# CIRCA: Library Book Reservation and Borrowing Management System

## Description

CIRCA is a Java desktop (Swing) application for managing a school library. Students can search the book catalog, borrow and return books, reserve books that are currently unavailable, and view their borrowing history. Librarians can approve or reject borrow requests, manage the book inventory, student accounts, borrowing records and returns, and can undo the most recent transaction if a mistake was made.

The project addresses two problems: slowdowns when the amount of library data grows, and the lack of a way to recover from transactional errors. It does this by using suitable data structures and algorithms instead of simple lists, and by keeping a stack of recent actions that can be undone.

**Main features**

- Login and registration (passwords are stored as SHA-256 hashes)
- Light and dark theme, switched with the theme button in the login screen and in every window
- A ready-made catalog of 100 real books, each with its ISBN-13, category, release date, publisher, language, number of pages, a five-sentence synopsis and a cover picture
- Book details: every book shows its cover, synopsis, publisher, language and pages in the catalog and in the librarian's book form
- Cover pictures are downloaded automatically from Open Library on the first start, and a librarian can also choose a picture (PNG, JPG or GIF) for any book
- Advanced book search by ID, title, author, ISBN, category or release date, with sorting and paging
- Release date range filter (type MM/dd/yyyy, pick from the calendar, or type just a year) and sorting by release date, for students and librarians
- Borrow request form: a student fills in a request form (purpose and agreement) and it is sent to the librarian, who approves or rejects it; an approved request becomes a loan, and the student sees the status and the librarian's note
- Borrowing and returning with due dates, **Due Today** and overdue status
- Borrowing limits: up to 5 books at a time, 7-day loans, up to 3 pending reservations, and no borrowing while a book is overdue
- Dashboard shows the books that are due today and the recently added books
- Performance line on every search, sort and filter screen showing the execution time and memory used by the last run (hover it for the exact numbers and the estimated time complexity)
- First-in-first-out reservation queue for books with no available copies
- Automatic update of book availability
- Borrowing history that can be browsed forward and backward
- Librarian dashboard: manage books, students, borrowing records and returns, plus undo
- Book Tracker: a live window that shows who has borrowed a book, the due dates and the current status
- Librarian date filters: release date (books), borrow / due / return date and "due today only" (borrowing records), due date and "due today only" (returns)
- Data saved to plain text (.txt) files and reloaded on the next start

**Data structures and algorithms used**

| Data structure / algorithm | Where it is used |
|---|---|
| Array | Display and lookup of records in tables and pages |
| Linked list | Books, users, borrow records and transactions |
| Doubly linked list | A student's transaction history (previous / next) |
| Queue | Reservation queue of each book (FIFO) |
| Hash table | Fast lookup of books, users, records by ID |
| Stack | Recent actions for undo (LIFO) |
| Merge sort | Sorting books, records and transactions |
| Binary search tree | Books ordered by title |

## Team Members

| Name | Role |
|---|---|
| John Peter Padillo | Project Lead, Developer |
| Red Liegh Gonzales | Developer |
| Carenne Ryssa Wong | Documentation, UI Developer |
| Isabel Victoria Francisco | UI/UX Developer |

## Requirements

- Java Development Kit (JDK) 11 or newer (the cover download uses the `java.net.http` module)
- No external libraries; the program uses only the standard Java library
- An internet connection is needed only on the first start, to download the book covers. Without it the program works normally and shows a "No picture yet" box until the covers are downloaded on a later start

## How to Run

1. Clone or download this repository and open a terminal in the project folder.
2. Compile the source code.

   macOS / Linux:
```
   mkdir -p out
   javac -d out $(find src -name "*.java")
```

   Windows (Command Prompt):
```
   mkdir out
   dir /s /b src\*.java > sources.txt
   javac -d out @sources.txt
```

3. Start the program from the project folder (the program reads `data/` and `images/` from the folder it is started in):
```
   java -cp out circa.Main
```

Alternatively, open the project in an IDE (NetBeans, IntelliJ IDEA, Eclipse), mark `src` as the source folder, set the working directory to the project folder, and run `circa.Main`.

### Default librarian account

On the first start the program creates one librarian account:

| ID | Password |
|---|---|
| LIB001 | admin123 |

Students create their own accounts with the **Register** button, or a librarian can add them in **Manage Students**.

### Book catalog

On the first start the program loads the 100 books defined in `src/circa/SampleBooks.java` (IDs `S001` to `S100`, three copies each). The librarian can then add, edit or delete books as normal.

- Each book has the ISBN-13 of one specific edition, so its cover picture can also be looked up online by searching the ISBN (for example on openlibrary.org or Google Books).
- The release date is the date the work was first published. The publisher and the number of pages belong to the edition of the ISBN and can differ from other printings.
- Categories used: Filipino Classics, Classic Literature, Romance, Fantasy, Horror, Dystopian, Science Fiction, Mystery & Thriller, Young Adult, Children's, Historical Fiction, Adventure, Biography & Memoir, History, Science, Philosophy, Self-Help, Business & Finance and Fiction.
- The catalog is loaded once. To load it again after editing `SampleBooks.java`, delete `data/library_books_v2.txt` and restart.

### Saved data

The `data/` folder holds `users.txt`, `books.txt`, `borrow_records.txt`, `borrow_requests.txt` and `transactions.txt`, and is updated after every change. Book cover pictures are kept in `data/covers/`. The `data/` folder is listed in `.gitignore`, so it is not uploaded to the repository and is created on the first start. To start again from an empty system, close the program and delete the `data/` folder. Data files saved by an earlier version (without book release dates) still load; those books simply show no release date until a librarian edits them. The undo history only lasts for the current session.

Two small marker files in `data/` stop the one-time setup from running again:

| File | Purpose | To repeat the step |
|---|---|---|
| `library_books_v2.txt` | The 100-book catalog was loaded | Delete the file and restart |
| `library_covers_done.txt` | The cover download was tried | Delete the file and restart |

Books that already have a cover are skipped when the covers are downloaded again.

### Borrowing rules

| Rule | Value |
|---|---|
| Loan period | 7 days |
| Books borrowed at the same time | 5 |
| Pending reservations per student | 3 |
| Borrowing while a book is overdue | Not allowed until it is returned |
| Borrow requests | Students request a book; it is issued only when the librarian approves. One pending request per book, and books held plus pending requests cannot exceed 5 |

The limits are the constants at the top of `service/BorrowingService.java`.

### Performance line

Search, sort and filter screens (catalog, books, students, borrowing records, returns, borrow requests, transaction history) show a line such as `Performance: Book search | 12 results | Time: 0.412 ms | Memory: 8.2 KB`. Time is measured with `System.nanoTime()`. Memory is the number of bytes the operation allocated, read from the JVM per thread. If the Java in use cannot count this (for example a trimmed-down runtime without the `jdk.management` module), the used heap is read instead, shown with a `~`, and it can be very small or zero for quick searches. Hovering over the line shows the exact numbers and the estimated time complexity of the operation.

### Logo

To show the CIRCA logo in the login screen and the window headers, keep `images/logo.png` (light theme) and `images/logo_dark.png` (dark theme) in the project folder (next to `src`) and run the program from that folder. If a file is missing, a placeholder box is shown instead.

## Project Structure

```
src/circa/
  Main.java              Program entry point
  AppContext.java        Creates and connects the repositories, services and controllers
  SampleBooks.java       The 100-book starting catalog and the cover download
  view/                  Swing windows, panels, dialogs and the light/dark theme
  controller/            Connects the views to the services (AuthController, StudentController, AdminController)
  service/               Business rules: books, users, borrowing, sorting and date parsing
  repository/            In-memory storage of books, users, records, requests and transactions
  storage/               Reading and writing the .txt data files
  model/                 Book, Student, Librarian, BorrowRecord, BorrowRequest, Transaction
  undo/                  Undo stack and the undoable actions (borrow, return, reserve)
  structures/            Own linked list, doubly linked list, queue, stack, hash table, merge sort and BST
  performance/           Time and memory measurement and complexity estimates
images/                  Logo files (light and dark)
GUI Screenshots/         Screenshots of the login page and the dashboards
data/                    Saved data files (created when the program runs)
uml/                     Class diagram
```

## GUI Screenshots

The screenshots are in the `GUI Screenshots` folder:

| File | Screen |
|---|---|
| `LOGIN PAGE.png` | Login page |
| `MAIN DASHBOARD.png` | Student main dashboard |
| `ADMIN DASHBOARD.png`, `ADMIN DASHBOARD 02.png`, `ADMIN DASHBOARD 03.png`, `ADMIN DASHBOARD 04.png` | Librarian dashboard and management screens |

## UML Diagram

The class diagram is in the `uml` folder: `class-diagram.png` (also available as `.pdf` and `.svg`).