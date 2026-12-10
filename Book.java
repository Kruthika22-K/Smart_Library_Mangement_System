public class Book {
    private int id;
    private String title;
    private String author;
    private String category;
    private boolean available;

    // Constructor without category (defaults to "General")
    public Book(int id, String title, String author) {
        this(id, title, author, "General");
    }

    public Book(int id, String title, String author, String category) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.category = category;
        this.available = true; // a new book is available by default
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getCategory() { return category; }
    public boolean isAvailable() { return available; }

    public void setTitle(String title) { this.title = title; }
    public void setAuthor(String author) { this.author = author; }
    public void setCategory(String category) { this.category = category; }
    public void setAvailable(boolean available) { this.available = available; }

    @Override
    public String toString() {
        return String.format("ID: %-4d | %-28s | %-22s | %-12s | %s",
                id, title, author, category, available ? "Available" : "Issued");
    }
}