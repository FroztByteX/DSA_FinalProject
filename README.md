# CIRCA: Library Book Reservation and Borrowing Management System

## Description

CIRCA is a Java desktop (Swing) application for managing a school library. Students can search the book catalog, borrow and return books, reserve books that are currently unavailable, and view their borrowing history. Librarians can approve or reject borrow requests, manage the book inventory, student accounts, borrowing records and returns, and can undo the most recent transaction if a mistake was made.

The project addresses two problems: slowdowns when the amount of library data grows, and the lack of a way to recover from transactional errors. It does this by using suitable data structures and algorithms instead of simple lists, and by keeping a stack of recent actions that can be undone.

**Main features**

- Login and registration (passwords are stored as SHA-256 hashes)
- Advanced book search by ID, title, author, ISBN, category or release date, with sorting and paging
- Release date range filter (type MM/dd/yyyy or just a year) and sorting by release date, for students and librarians
- Borrow request form: a student fills in a request form (purpose and agreement) and it is sent to the librarian, who approves or rejects it; an approved request becomes a loan, and the student sees the status and the librarian's note
- Borrowing and returning with due dates, **Due Today** and overdue status
- Borrowing limits: up to 5 books at a time, 7-day loans, up to 3 pending reservations, and no borrowing while a book is overdue
- Dashboard shows the books that are due today
- Performance line on every search, sort and filter screen showing the execution time and memory used by the last run (hover it for the exact numbers)
- First-in-first-out reservation queue for books with no available copies
- Automatic update of book availability
- Borrowing history that can be browsed forward and backward
- Librarian dashboard: manage books, students, borrowing records and returns, plus undo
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

3. Start the program:
```
   java -cp out circa.Main
```

Alternatively, open the project in an IDE (NetBeans, IntelliJ IDEA, Eclipse), mark `src` as the source folder, and run `circa.Main`.

### Saved data

The `data/` folder holds `users.txt`, `books.txt`, `borrow_records.txt`, `borrow_requests.txt` and `transactions.txt`, and is updated after every change. To start again from an empty system, close the program and delete the `data/` folder. Data files saved by an earlier version (without book release dates) still load; those books simply show no release date until a librarian edits them. The undo history only lasts for the current session.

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

Search, sort and filter screens (catalog, books, students, borrowing records, returns, borrow requests, transaction history) show a line such as `Performance: Book search | 12 results | Time: 0.412 ms | Memory: 8.2 KB`. Time is measured with `System.nanoTime()`. Memory is the number of bytes the operation allocated, read from the JVM per thread. If the Java in use cannot count this (for example a trimmed-down runtime without the `jdk.management` module), the used heap is read instead, shown with a `~`, and it can be very small or zero for quick searches.

### Logo

To show the CIRCA logo in the login screen and the window headers, save it as `images/logo.png` in the project folder (next to `src`) and run the program from that folder. If the file is missing, a placeholder box is shown instead.

## Project Structure

```
src/circa/
  view/         Swing windows and screens
  controller/   Connects the screens to the services
  service/      Business rules (borrowing, books, users)
  repository/   Storage of records in memory using the data structures
  storage/      Text file saving and loading
  model/        Book, Student, Librarian, BorrowRecord, Transaction
  undo/         Undoable actions and the undo manager
  structures/   Linked lists, queue, stack, hash table, BST, merge sort
  performance/  Timing and memory measurement shown on the search screens
uml/            UML class diagram (PNG, PDF, SVG)
```

## UML Diagram

The class diagram is in the `uml` folder: `class-diagram.png` (also available as `.pdf` and `.svg`).

 
 