package model;

public abstract class Transaction {

    private String id;
    private String title;
    private String category;
    private double amount;
    private String date;

    public Transaction(String id, String title, String category,
                       double amount, String date) {
        this.id = id;
        this.title = title;
        this.category = category;
        this.amount = amount;
        this.date = date;
    }

    public String getId() {
        return id;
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

    public void setTitle(String title) {
        this.title = title;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public void setDate(String date) {
        this.date = date;
    }

    // Abstract methods: every child class must define these
    public abstract String getType();

    public abstract String getExtraInfo();

    public abstract void displayDetails();
}
