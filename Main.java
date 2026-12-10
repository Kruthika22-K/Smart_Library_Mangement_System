import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static Scanner sc = new Scanner(System.in);

    // One shared object of each service, used by every module
    private static BookService bookService = new BookService();
    private static MemberService memberService = new MemberService();
    private static LoanService loanService = new LoanService(bookService, memberService);
    private static SmartSearchService searchService = new SmartSearchService();
    private static RecommendationService recommendationService =
            new RecommendationService(bookService, loanService);

    public static void main(String[] args) {
        System.out.println("=====================================");
        System.out.println("   SMART LIBRARY MANAGEMENT SYSTEM   ");
        System.out.println("=====================================");
        showOverdueAlerts();

        int choice;
        do {
            System.out.println("\n========== MAIN MENU ==========");
            System.out.println("1. Book Management");
            System.out.println("2. Member Management");
            System.out.println("3. Issue & Return Books");
            System.out.println("4. Smart Features (search / recommendations / popular)");
            System.out.println("5. Library Dashboard");
            System.out.println("6. Overdue Book Alerts");
            System.out.println("7. Load Sample Data (for demo)");
            System.out.println("0. Exit");
            choice = readInt("Enter choice: ");

            switch (choice) {
                case 1: bookMenu(); break;
                case 2: memberMenu(); break;
                case 3: loanMenu(); break;
                case 4: smartMenu(); break;
                case 5: showDashboard(); break;
                case 6: showOverdueAlerts(); break;
                case 7: loadSampleData(); break;
                case 0: System.out.println("Thank you for using the library system. Goodbye!"); break;
                default: System.out.println("Invalid choice. Try again.");
            }
        } while (choice != 0);
    }

    // ===================== MODULE 1: BOOKS =====================
    private static void bookMenu() {
        int choice;
        do {
            System.out.println("\n--- Book Management ---");
            System.out.println("1. Add Book");
            System.out.println("2. Delete Book");
            System.out.println("3. Update Book");
            System.out.println("4. Display Available Books");
            System.out.println("5. Display All Books");
            System.out.println("6. Search Book (ID / Title / Author)");
            System.out.println("7. Check Availability");
            System.out.println("0. Back");
            choice = readInt("Enter choice: ");

            switch (choice) {
                case 1:
                    int id = readInt("Book ID: ");
                    String title = readText("Title: ");
                    String author = readText("Author: ");
                    String category = readText("Category (e.g. Programming, Fiction): ");
                    if (title.isEmpty() || author.isEmpty()) {
                        System.out.println("Title and author cannot be empty.");
                    } else {
                        bookService.addBook(new Book(id, title, author, category.isEmpty() ? "General" : category));
                    }
                    break;
                case 2:
                    int delId = readInt("Book ID to delete: ");
                    if (loanService.hasActiveLoanForBook(delId)) {
                        System.out.println("This book is currently issued. Return it before deleting.");
                    } else {
                        bookService.deleteBook(delId);
                    }
                    break;
                case 3:
                    int upId = readInt("Book ID to update: ");
                    String newTitle = readText("New title (blank to keep): ");
                    String newAuthor = readText("New author (blank to keep): ");
                    String newCategory = readText("New category (blank to keep): ");
                    bookService.updateBook(upId, newTitle, newAuthor, newCategory);
                    break;
                case 4:
                    bookService.displayAvailableBooks();
                    break;
                case 5:
                    bookService.displayAllBooks();
                    break;
                case 6:
                    System.out.println("Search by: 1. ID   2. Title   3. Author");
                    int type = readInt("Enter option: ");
                    if (type == 1) {
                        Book b = bookService.searchById(readInt("Enter ID: "));
                        System.out.println(b != null ? b : "No book found.");
                    } else if (type == 2) {
                        printBooks(bookService.searchByTitle(readText("Enter title: ")));
                    } else if (type == 3) {
                        printBooks(bookService.searchByAuthor(readText("Enter author: ")));
                    } else {
                        System.out.println("Invalid search option.");
                    }
                    break;
                case 7:
                    int cid = readInt("Book ID: ");
                    if (bookService.getBook(cid) == null) {
                        System.out.println("Book not found.");
                    } else {
                        System.out.println(bookService.isBookAvailable(cid)
                                ? "Book is available." : "Book is currently issued.");
                    }
                    break;
                case 0: break;
                default: System.out.println("Invalid choice.");
            }
        } while (choice != 0);
    }

    // ===================== MODULE 2: MEMBERS =====================
    private static void memberMenu() {
        int choice;
        do {
            System.out.println("\n--- Member Management ---");
            System.out.println("1. Register Student");
            System.out.println("2. Delete Member");
            System.out.println("3. Update Member Details");
            System.out.println("4. Display All Members");
            System.out.println("5. Search Member by ID");
            System.out.println("6. Update Contact Details");
            System.out.println("0. Back");
            choice = readInt("Enter choice: ");

            switch (choice) {
                case 1:
                    int id = readInt("Member ID: ");
                    String name = readText("Name: ");
                    String email = readText("Email: ");
                    String phone = readText("Phone: ");
                    if (name.isEmpty()) {
                        System.out.println("Name cannot be empty.");
                    } else {
                        memberService.registerMember(new Member(id, name, email, phone));
                    }
                    break;
                case 2:
                    int delId = readInt("Member ID to delete: ");
                    if (loanService.countActiveLoans(delId) > 0) {
                        System.out.println("This member still has borrowed books. Return them first.");
                    } else {
                        memberService.deleteMember(delId);
                    }
                    break;
                case 3:
                    int upId = readInt("Member ID to update: ");
                    String newName = readText("New name (blank to keep): ");
                    String newEmail = readText("New email (blank to keep): ");
                    String newPhone = readText("New phone (blank to keep): ");
                    memberService.updateMember(upId, newName, newEmail, newPhone);
                    break;
                case 4:
                    memberService.displayAllMembers();
                    break;
                case 5:
                    Member m = memberService.searchById(readInt("Enter Member ID: "));
                    System.out.println(m != null ? m : "No member found.");
                    break;
                case 6:
                    int cid = readInt("Member ID: ");
                    String ce = readText("New email (blank to keep): ");
                    String cp = readText("New phone (blank to keep): ");
                    memberService.updateContactDetails(cid, ce, cp);
                    break;
                case 0: break;
                default: System.out.println("Invalid choice.");
            }
        } while (choice != 0);
    }

    // ===================== MODULE 3: ISSUE & RETURN =====================
    private static void loanMenu() {
        int choice;
        do {
            System.out.println("\n--- Issue & Return ---");
            System.out.println("1. Issue Book");
            System.out.println("2. Return Book");
            System.out.println("3. Borrowing History (all)");
            System.out.println("4. Borrowing History of a Member");
            System.out.println("5. Check Overdue Books");
            System.out.println("0. Back");
            choice = readInt("Enter choice: ");

            switch (choice) {
                case 1:
                    int bookId = readInt("Book ID: ");
                    int memberId = readInt("Member ID: ");
                    loanService.issueBook(bookId, memberId);
                    break;
                case 2:
                    loanService.returnBook(readInt("Book ID to return: "));
                    break;
                case 3:
                    loanService.displayHistory();
                    break;
                case 4:
                    loanService.displayMemberHistory(readInt("Member ID: "));
                    break;
                case 5:
                    loanService.displayOverdueBooks();
                    break;
                case 0: break;
                default: System.out.println("Invalid choice.");
            }
        } while (choice != 0);
    }

    // ===================== MODULE 4: SMART FEATURES =====================
    private static void smartMenu() {
        int choice;
        do {
            System.out.println("\n--- Smart Features ---");
            System.out.println("1. Smart Book Search");
            System.out.println("2. Recommend Books for a Member (based on borrowing history)");
            System.out.println("3. Recommend Books by Preferred Category");
            System.out.println("4. Display Popular Books");
            System.out.println("0. Back");
            choice = readInt("Enter choice: ");

            switch (choice) {
                case 1:
                    String query = readText("Search (title / author / category / words): ");
                    searchService.displaySmartSearch(bookService.getAllBooks(), query);
                    break;
                case 2:
                    int mid = readInt("Member ID: ");
                    if (memberService.getMember(mid) == null) {
                        System.out.println("Member not found.");
                    } else {
                        recommendationService.recommendForMember(mid);
                    }
                    break;
                case 3:
                    recommendationService.recommendByCategory(readText("Preferred category: "));
                    break;
                case 4:
                    recommendationService.displayPopularBooks(5);
                    break;
                case 0: break;
                default: System.out.println("Invalid choice.");
            }
        } while (choice != 0);
    }

    // ===================== DASHBOARD & ALERTS =====================
    private static void showDashboard() {
        int total = bookService.getAllBooks().size();
        int available = 0;
        for (Book b : bookService.getAllBooks()) {
            if (b.isAvailable()) available++;
        }
        int active = 0;
        for (Loan l : loanService.getLoans()) {
            if (!l.isReturned()) active++;
        }

        System.out.println("\n=========== LIBRARY DASHBOARD ===========");
        System.out.println("Date                  : " + LocalDate.now());
        System.out.println("Total books           : " + total);
        System.out.println("Available books       : " + available);
        System.out.println("Issued books          : " + (total - available));
        System.out.println("Registered members    : " + memberService.getAllMembers().size());
        System.out.println("Active loans          : " + active);
        System.out.println("Overdue books         : " + loanService.getOverdueLoans().size());
        System.out.println("Fines collected       : Rs. " + loanService.getTotalFinesCollected());
        System.out.println("Fines pending (overdue): Rs. " + loanService.getOutstandingFines());
        System.out.println("=========================================");
        recommendationService.displayPopularBooks(3);
    }

    private static void showOverdueAlerts() {
        int count = loanService.getOverdueLoans().size();
        if (count > 0) {
            System.out.println("\n*** ALERT: " + count + " book(s) are overdue! ***");
        }
        loanService.displayOverdueBooks();
    }

    // ===================== SAMPLE DATA (for demo) =====================
    private static void loadSampleData() {
        bookService.addBook(new Book(101, "Java Programming", "James Gosling", "Programming"));
        bookService.addBook(new Book(102, "Data Structures", "Mark Weiss", "Programming"));
        bookService.addBook(new Book(103, "Clean Code", "Robert Martin", "Programming"));
        bookService.addBook(new Book(104, "The Alchemist", "Paulo Coelho", "Fiction"));
        bookService.addBook(new Book(105, "Harry Potter", "J.K. Rowling", "Fantasy"));
        bookService.addBook(new Book(106, "Wings of Fire", "A.P.J. Abdul Kalam", "Biography"));
        bookService.addBook(new Book(107, "Atomic Habits", "James Clear", "Self-Help"));
        bookService.addBook(new Book(108, "Python Crash Course", "Eric Matthes", "Programming"));

        memberService.registerMember(new Member(1, "Kruthika", "kruthika@mail.com", "9000000001"));
        memberService.registerMember(new Member(2, "Nisha", "nisha@mail.com", "9000000002"));
        memberService.registerMember(new Member(3, "Arun", "arun@mail.com", "9000000003"));

        LocalDate today = LocalDate.now();
        // old returned loan (late, so it has a fine) and a few current loans
        loanService.issueBook(101, 2, today.minusDays(40));
        loanService.returnBook(101, today.minusDays(20));
        loanService.issueBook(101, 1, today.minusDays(20)); // overdue
        loanService.issueBook(104, 2, today.minusDays(3));
        loanService.issueBook(102, 3, today.minusDays(1));
        System.out.println("\nSample data loaded (8 books, 3 members, 4 loans).");
    }

    // ===================== INPUT HELPERS =====================
    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = sc.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private static String readText(String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim();
    }

    private static void printBooks(List<Book> list) {
        if (list.isEmpty()) {
            System.out.println("No books found.");
        } else {
            for (Book b : list) System.out.println(b);
        }
    }
}
