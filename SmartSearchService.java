import java.util.ArrayList;
import java.util.List;

public class SmartSearchService {

    // Smart search: type any words ("java programming", "kalam", "fiction", a book ID...).
    // Matches title, author, category and ID, tolerates small spelling mistakes,
    // and returns the best matches first.
    public List<Book> smartSearch(List<Book> books, String query) {
        List<Book> result = new ArrayList<>();
        if (query == null || query.trim().isEmpty()) return result;

        String[] tokens = query.toLowerCase().trim().split("\\s+");
        List<Integer> scores = new ArrayList<>();

        for (Book book : books) {
            int score = 0;
            for (String token : tokens) {
                score += scoreToken(book, token);
            }
            if (score > 0) {
                // insert in order of score (highest first)
                int pos = 0;
                while (pos < scores.size() && scores.get(pos) >= score) pos++;
                result.add(pos, book);
                scores.add(pos, score);
            }
        }
        return result;
    }

    public void displaySmartSearch(List<Book> books, String query) {
        List<Book> found = smartSearch(books, query);
        System.out.println("\n--- Smart Search Results for \"" + query + "\" ---");
        if (found.isEmpty()) {
            System.out.println("No matching books found.");
            return;
        }
        for (Book book : found) System.out.println(book);
    }

    private int scoreToken(Book book, String token) {
        String title = nullToEmpty(book.getTitle()).toLowerCase();
        String author = nullToEmpty(book.getAuthor()).toLowerCase();
        String category = nullToEmpty(book.getCategory()).toLowerCase();

        int score = 0;
        if (String.valueOf(book.getId()).equals(token)) score += 5;
        if (title.contains(token)) score += 3;
        if (author.contains(token)) score += 2;
        if (category.contains(token)) score += 2;

        // spelling tolerance: "pyhton" still finds "python"
        if (score == 0 && token.length() >= 4) {
            if (fuzzyMatch(title, token) || fuzzyMatch(author, token) || fuzzyMatch(category, token)) {
                score += 1;
            }
        }
        return score;
    }

    private boolean fuzzyMatch(String text, String token) {
        for (String word : text.split("[^a-z0-9]+")) {
            if (word.length() >= 3 && distance(word, token) <= 1) return true;
        }
        return false;
    }

    // Levenshtein edit distance
    private int distance(String a, String b) {
        int[][] dp = new int[a.length() + 1][b.length() + 1];
        for (int i = 0; i <= a.length(); i++) dp[i][0] = i;
        for (int j = 0; j <= b.length(); j++) dp[0][j] = j;
        for (int i = 1; i <= a.length(); i++) {
            for (int j = 1; j <= b.length(); j++) {
                int cost = a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1;
                dp[i][j] = Math.min(Math.min(dp[i - 1][j] + 1, dp[i][j - 1] + 1), dp[i - 1][j - 1] + cost);
            }
        }
        return dp[a.length()][b.length()];
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }
}
