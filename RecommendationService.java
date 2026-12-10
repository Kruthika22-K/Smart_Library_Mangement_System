import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RecommendationService {
    private BookService bookService;
    private LoanService loanService;

    public RecommendationService(BookService bookService, LoanService loanService) {
        this.bookService = bookService;
        this.loanService = loanService;
    }

    // Recommend based on the categories of books the member borrowed before
    public void recommendForMember(int memberId) {
        List<Integer> borrowedIds = loanService.getBookIdsBorrowedBy(memberId);

        // count how often each category was borrowed
        Map<String, Integer> categoryCount = new HashMap<>();
        for (int id : borrowedIds) {
            Book b = bookService.getBook(id);
            if (b != null) categoryCount.merge(b.getCategory().toLowerCase(), 1, Integer::sum);
        }

        System.out.println("\n--- Recommended Books for Member " + memberId + " ---");
        if (categoryCount.isEmpty()) {
            System.out.println("No borrowing history yet, so here are the popular books instead:");
            displayPopularBooks(5);
            return;
        }

        // pick available, not-yet-borrowed books from the preferred categories (best category first)
        List<Book> picks = new ArrayList<>();
        List<Integer> pickScores = new ArrayList<>();
        for (Book b : bookService.getAllBooks()) {
            Integer score = categoryCount.get(b.getCategory().toLowerCase());
            if (score != null && b.isAvailable() && !borrowedIds.contains(b.getId())) {
                int pos = 0;
                while (pos < pickScores.size() && pickScores.get(pos) >= score) pos++;
                picks.add(pos, b);
                pickScores.add(pos, score);
            }
        }

        if (picks.isEmpty()) {
            System.out.println("No new books available in your preferred categories right now.");
            return;
        }
        int shown = 0;
        for (Book b : picks) {
            System.out.println(b);
            if (++shown == 5) break;
        }
    }

    // Recommend by a preferred category typed by the user
    public void recommendByCategory(String category) {
        System.out.println("\n--- Available Books in Category \"" + category + "\" ---");
        boolean found = false;
        for (Book b : bookService.getAllBooks()) {
            if (b.getCategory().equalsIgnoreCase(category.trim()) && b.isAvailable()) {
                System.out.println(b);
                found = true;
            }
        }
        if (!found) System.out.println("No available books in this category.");
    }

    // Popular books = most borrowed
    public void displayPopularBooks(int top) {
        Map<Integer, Integer> counts = loanService.getBorrowCounts();
        List<Book> sorted = new ArrayList<>();
        for (Book b : bookService.getAllBooks()) {
            if (counts.containsKey(b.getId())) sorted.add(b);
        }
        // simple sort by borrow count (highest first)
        sorted.sort((x, y) -> counts.get(y.getId()) - counts.get(x.getId()));

        System.out.println("\n--- Popular Books ---");
        if (sorted.isEmpty()) {
            System.out.println("No borrowing data yet.");
            return;
        }
        int rank = 1;
        for (Book b : sorted) {
            System.out.println("#" + rank + " | Borrowed " + counts.get(b.getId()) + " time(s) | "
                    + b.getTitle() + " by " + b.getAuthor());
            if (rank++ == top) break;
        }
    }
}
