import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LoanService {
    public static final int LOAN_DAYS = 14;               // books are issued for 14 days
    public static final double FINE_PER_DAY = 2.0;        // fine per late day (Rs.)
    public static final int MAX_BOOKS_PER_MEMBER = 3;     // active loans allowed per member

    private List<Loan> loans = new ArrayList<>();
    private BookService bookService;
    private MemberService memberService;
    private int nextLoanId = 1;

    public LoanService(BookService bookService, MemberService memberService) {
        this.bookService = bookService;
        this.memberService = memberService;
    }

    // 1 + 3 + 4. Issue a book (issue date = today, due date = issue date + 14 days)
    public Loan issueBook(int bookId, int memberId) {
        return issueBook(bookId, memberId, LocalDate.now());
    }

    public Loan issueBook(int bookId, int memberId, LocalDate issueDate) {
        Book book = bookService.getBook(bookId);
        if (book == null) {
            System.out.println("Book not found with ID " + bookId);
            return null;
        }
        Member member = memberService.getMember(memberId);
        if (member == null) {
            System.out.println("Member not found with ID " + memberId);
            return null;
        }
        if (!book.isAvailable()) {
            System.out.println("Sorry, \"" + book.getTitle() + "\" is already issued.");
            return null;
        }
        if (countActiveLoans(memberId) >= MAX_BOOKS_PER_MEMBER) {
            System.out.println(member.getName() + " has already borrowed " + MAX_BOOKS_PER_MEMBER
                    + " books. Return one before borrowing another.");
            return null;
        }
        Loan loan = new Loan(nextLoanId++, bookId, memberId, issueDate, issueDate.plusDays(LOAN_DAYS));
        loans.add(loan);
        book.setAvailable(false);
        System.out.println("Book issued: \"" + book.getTitle() + "\" to " + member.getName());
        System.out.println("Issue date: " + loan.getIssueDate() + " | Due date: " + loan.getDueDate());
        return loan;
    }

    // 2 + 5. Return a book and calculate the late fine
    public Loan returnBook(int bookId) {
        return returnBook(bookId, LocalDate.now());
    }

    public Loan returnBook(int bookId, LocalDate returnDate) {
        Loan loan = findActiveLoanByBook(bookId);
        if (loan == null) {
            System.out.println("No active loan found for book ID " + bookId);
            return null;
        }
        double fine = calculateFine(loan, returnDate);
        loan.setReturnDate(returnDate);
        loan.setFine(fine);
        Book book = bookService.getBook(bookId);
        if (book != null) book.setAvailable(true);
        System.out.println("Book returned on " + returnDate + ".");
        if (fine > 0) {
            System.out.println("Late return! Fine to pay: Rs. " + fine);
        } else {
            System.out.println("Returned on time. No fine.");
        }
        return loan;
    }

    // 5. Fine = late days x fine per day
    public double calculateFine(Loan loan, LocalDate asOfDate) {
        long lateDays = ChronoUnit.DAYS.between(loan.getDueDate(), asOfDate);
        return lateDays > 0 ? lateDays * FINE_PER_DAY : 0;
    }

    // 7. Overdue check
    public boolean isOverdue(Loan loan) {
        return !loan.isReturned() && LocalDate.now().isAfter(loan.getDueDate());
    }

    public List<Loan> getOverdueLoans() {
        List<Loan> result = new ArrayList<>();
        for (Loan l : loans) {
            if (isOverdue(l)) result.add(l);
        }
        return result;
    }

    // 7. Display overdue books
    public void displayOverdueBooks() {
        List<Loan> overdue = getOverdueLoans();
        System.out.println("\n--- Overdue Books ---");
        if (overdue.isEmpty()) {
            System.out.println("No overdue books.");
            return;
        }
        for (Loan l : overdue) {
            long daysLate = ChronoUnit.DAYS.between(l.getDueDate(), LocalDate.now());
            System.out.println(describe(l) + " | " + daysLate + " day(s) late | Fine so far: Rs. "
                    + calculateFine(l, LocalDate.now()));
        }
    }

    // 6. Display borrowed book history (all) or for one member
    public void displayHistory() {
        System.out.println("\n--- Borrowed Book History ---");
        if (loans.isEmpty()) {
            System.out.println("No borrowing records yet.");
            return;
        }
        for (Loan l : loans) System.out.println(describe(l));
    }

    public void displayMemberHistory(int memberId) {
        Member m = memberService.getMember(memberId);
        System.out.println("\n--- Borrowing History"
                + (m != null ? " of " + m.getName() : " of member " + memberId) + " ---");
        boolean found = false;
        for (Loan l : loans) {
            if (l.getMemberId() == memberId) {
                System.out.println(describe(l));
                found = true;
            }
        }
        if (!found) System.out.println("No borrowing records for this member.");
    }

    // ---------- helpers used by other modules ----------
    public List<Loan> getLoans() {
        return loans;
    }

    public boolean hasActiveLoanForBook(int bookId) {
        return findActiveLoanByBook(bookId) != null;
    }

    public int countActiveLoans(int memberId) {
        int count = 0;
        for (Loan l : loans) {
            if (l.getMemberId() == memberId && !l.isReturned()) count++;
        }
        return count;
    }

    public List<Integer> getBookIdsBorrowedBy(int memberId) {
        List<Integer> ids = new ArrayList<>();
        for (Loan l : loans) {
            if (l.getMemberId() == memberId) ids.add(l.getBookId());
        }
        return ids;
    }

    // bookId -> number of times it was borrowed
    public Map<Integer, Integer> getBorrowCounts() {
        Map<Integer, Integer> counts = new HashMap<>();
        for (Loan l : loans) {
            counts.merge(l.getBookId(), 1, Integer::sum);
        }
        return counts;
    }

    public double getTotalFinesCollected() {
        double total = 0;
        for (Loan l : loans) {
            if (l.isReturned()) total += l.getFine();
        }
        return total;
    }

    public double getOutstandingFines() {
        double total = 0;
        for (Loan l : getOverdueLoans()) total += calculateFine(l, LocalDate.now());
        return total;
    }

    private Loan findActiveLoanByBook(int bookId) {
        for (Loan l : loans) {
            if (l.getBookId() == bookId && !l.isReturned()) return l;
        }
        return null;
    }

    private String describe(Loan l) {
        Book b = bookService.getBook(l.getBookId());
        Member m = memberService.getMember(l.getMemberId());
        String title = b != null ? b.getTitle() : "(deleted book " + l.getBookId() + ")";
        String name = m != null ? m.getName() : "(deleted member " + l.getMemberId() + ")";
        String status = l.isReturned()
                ? "Returned " + l.getReturnDate() + (l.getFine() > 0 ? " (Fine Rs. " + l.getFine() + ")" : "")
                : (isOverdue(l) ? "OVERDUE" : "Borrowed");
        return String.format("Loan #%-3d | %-26s | %-14s | Issued: %s | Due: %s | %s",
                l.getLoanId(), title, name, l.getIssueDate(), l.getDueDate(), status);
    }
}