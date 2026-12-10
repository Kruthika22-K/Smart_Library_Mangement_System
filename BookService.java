import java.util.ArrayList;
import java.util.List;

public class BookService {
    private List<Book> books = new ArrayList<>();

    // 1. Add new book
    public boolean addBook(Book book) {
        if (findById(book.getId()) != null) {
            System.out.println("A book with ID " + book.getId() + " already exists.");
            return false;
        }
        books.add(book);
        System.out.println("Book added successfully.");
        return true;
    }

    // 2. Delete book
    public boolean deleteBook(int id) {
        Book book = findById(id);
        if (book == null) {
            System.out.println("Book not found with ID " + id);
            return false;
        }
        books.remove(book);
        System.out.println("Book deleted successfully.");
        return true;
    }

    // 3. Update book details (null or blank keeps the old value)
    public boolean updateBook(int id, String newTitle, String newAuthor, String newCategory) {
        Book book = findById(id);
        if (book == null) {
            System.out.println("Book not found with ID " + id);
            return false;
        }
        if (newTitle != null && !newTitle.trim().isEmpty()) book.setTitle(newTitle.trim());
        if (newAuthor != null && !newAuthor.trim().isEmpty()) book.setAuthor(newAuthor.trim());
        if (newCategory != null && !newCategory.trim().isEmpty()) book.setCategory(newCategory.trim());
        System.out.println("Book updated successfully.");
        return true;
    }

    // Older version without category (still works)
    public boolean updateBook(int id, String newTitle, String newAuthor) {
        return updateBook(id, newTitle, newAuthor, null);
    }

    // 4. Display all available books
    public void displayAvailableBooks() {
        boolean found = false;
        System.out.println("\n--- Available Books ---");
        for (Book b : books) {
            if (b.isAvailable()) {
                System.out.println(b);
                found = true;
            }
        }
        if (!found) System.out.println("No available books.");
    }

    // Display every book (available or issued)
    public void displayAllBooks() {
        System.out.println("\n--- All Books ---");
        if (books.isEmpty()) {
            System.out.println("Library has no books.");
            return;
        }
        for (Book b : books) System.out.println(b);
    }

    // 5. Search by ID / title / author
    public Book searchById(int id) {
        return findById(id);
    }

    public List<Book> searchByTitle(String title) {
        List<Book> result = new ArrayList<>();
        for (Book b : books) {
            if (b.getTitle().toLowerCase().contains(title.toLowerCase())) result.add(b);
        }
        return result;
    }

    public List<Book> searchByAuthor(String author) {
        List<Book> result = new ArrayList<>();
        for (Book b : books) {
            if (b.getAuthor().toLowerCase().contains(author.toLowerCase())) result.add(b);
        }
        return result;
    }

    // 6. Check book availability
    public boolean isBookAvailable(int id) {
        Book book = findById(id);
        return book != null && book.isAvailable();
    }

    // Used by other modules
    public Book getBook(int id) {
        return findById(id);
    }

    public List<Book> getAllBooks() {
        return books;
    }

    private Book findById(int id) {
        for (Book b : books) {
            if (b.getId() == id) return b;
        }
        return null;
    }
}