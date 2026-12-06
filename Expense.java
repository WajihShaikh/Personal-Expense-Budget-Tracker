public class Expense {

    private String title;
    private String category;
    private double amount;
    private String date;

    public Expense(String title, String category, double amount, String date) {
        this.title = title;
        this.category = category;
        this.amount = amount;
        this.date = date;
    }

    public String getTitle() {
        return title;
    }

    public String getCategory() {
        return category;
    }

    public double getAmount() {
        return amount;
    }

    public String getDate() {
        return date;
    }

    // used when saving to file
    public String toFileLine() {
        return title + ";" + category + ";" + amount + ";" + date;
    }
}
